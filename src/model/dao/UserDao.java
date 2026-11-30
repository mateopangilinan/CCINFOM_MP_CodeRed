package model.dao;

import model.entity.*;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * UserDao.java
 *
 * Contains SQL for accounts, password-hash lookup, account locks, related-record counts and
 * cached averages. It uses connections supplied by services and applies ownership restrictions to
 * scoped queries.
 */
public final class UserDao {
    private static final String COLUMNS =
            """
                user_id,
                name,
                email,
                avg_cycle_length,
                avg_period_length,
                created_at,
                role
            """;

    // Convert one database row into an entity, preserving optional values as null.
    private User read(ResultSet r) throws SQLException {
        return new User(
                r.getInt("user_id"),
                r.getString("name"),
                r.getString("email"),
                r.getBigDecimal("avg_cycle_length"),
                r.getBigDecimal("avg_period_length"),
                Jdbc.date(r, "created_at"),
                r.getString("role"));
    }

    // Find an account by normalized email for the login service.
    public User byEmail(Connection c, String email) throws SQLException {
        try (var p =
                        Jdbc.statement(
                                c,
                                "SELECT\n"
                                        + COLUMNS
                                        + """
                                        FROM users
                                        WHERE email = ?
                                        """,
                                email);
                var r = p.executeQuery()) {
            if (r.next()) {
                return read(r);
            } else {
                return null;
            }
        }
    }

    // Read the stored hash only for password checks; it is never part of a User entity.
    public String password(Connection c, int id) throws SQLException {
        try (var p =
                        Jdbc.statement(
                                c,
                                """
                                SELECT password
                                FROM users
                                WHERE user_id = ?
                                """,
                                id);
                var r = p.executeQuery()) {
            if (r.next()) {
                return r.getString(1);
            } else {
                return null;
            }
        }
    }

    // Look up one ID and apply the ownership condition in the same SQL query.
    public User find(Connection c, int id, int scope) throws SQLException {
        try (var p =
                        Jdbc.statement(
                                c,
                                "SELECT\n"
                                        + COLUMNS
                                        + """
                                        FROM users
                                        WHERE user_id = ? AND (? = 0 OR user_id = ?)
                                        """,
                                id,
                                scope,
                                scope);
                var r = p.executeQuery()) {
            if (r.next()) {
                return read(r);
            } else {
                return null;
            }
        }
    }

    // Return only the rows allowed by scope and the selected filters.
    public List<User> list(Connection c, int scope, Integer owner, LocalDate from, LocalDate until)
            throws SQLException {
        List<User> rows = new ArrayList<>();
        try (var p =
                        Jdbc.statement(
                                c,
                                "SELECT\n"
                                        + COLUMNS
                                        + """
                                        FROM users
                                        WHERE (? = 0 OR user_id = ?)
                                            AND (? IS NULL OR user_id = ?)
                                            AND (? IS NULL OR created_at >= ?)
                                            AND (? IS NULL OR created_at < ?)
                                        ORDER BY user_id
                                        """,
                                scope,
                                scope,
                                owner,
                                owner,
                                from,
                                from,
                                until,
                                until);
                var r = p.executeQuery()) {
            while (r.next()) rows.add(read(r));
        }
        return rows;
    }

    // Insert the supplied values using the service's Connection and return the new ID.
    public int insert(
            Connection c, String name, String email, String hash, String role, LocalDate date)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        INSERT INTO users (name, email, password, role, created_at)
                        VALUES (?, ?, ?, ?, ?)
                        """,
                        name,
                        email,
                        hash,
                        role,
                        date)) {
            return Jdbc.insert(p);
        }
    }

    // Update the permitted row using bound values; the service controls the transaction.
    public void update(
            Connection c, int id, int scope, String name, String email, String role, String hash)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        UPDATE users
                        SET name = ?, email = ?, role = ?, password = COALESCE(?, password)
                        WHERE user_id = ? AND (? = 0 OR user_id = ?)
                        """,
                        name,
                        email,
                        role,
                        hash,
                        id,
                        scope,
                        scope)) {
            Jdbc.changed(p);
        }
    }

    // Delete only a row allowed by scope; related rows follow the schema's foreign-key rules.
    public void delete(Connection c, int id, int scope) throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        DELETE FROM users
                        WHERE user_id = ? AND (? = 0 OR user_id = ?)
                        """,
                        id,
                        scope,
                        scope)) {
            Jdbc.changed(p);
        }
    }

    // Lock this account row until the surrounding service transaction finishes.
    public boolean lock(Connection c, int id, int scope) throws SQLException {
        try (var p =
                        Jdbc.statement(
                                c,
                                """
                                SELECT user_id
                                FROM users
                                WHERE user_id = ? AND (? = 0 OR user_id = ?) FOR
                                UPDATE
                                """,
                                id,
                                scope,
                                scope);
                var r = p.executeQuery()) {
            return r.next();
        }
    }

    // Lock the admin rows in ID order so concurrent edits cannot remove every admin.
    public int lockAdmins(Connection c) throws SQLException {
        int count = 0;
        try (var p =
                        Jdbc.statement(
                                c,
                                """
                                SELECT user_id
                                FROM users
                                WHERE role = 'admin'
                                ORDER BY user_id FOR
                                UPDATE
                                """);
                var r = p.executeQuery()) {
            while (r.next()) count++;
        }
        return count;
    }

    // Save both calculated averages using the same transaction as the cycle change.
    public void averages(Connection c, int id, BigDecimal cycle, BigDecimal period)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        UPDATE users
                        SET avg_cycle_length = ?, avg_period_length = ?
                        WHERE user_id = ?
                        """,
                        cycle,
                        period,
                        id)) {
            Jdbc.changed(p);
        }
    }

    // Count the related records so the controller can explain the effect of deleting an account.
    public int[] affected(Connection c, int id, int scope) throws SQLException {
        try (var p =
                        Jdbc.statement(
                                c,
                                """
                                SELECT
                                    (
                                        SELECT COUNT(*)
                                        FROM cycles
                                        WHERE user_id = u.user_id
                                    ),
                                    (
                                        SELECT COUNT(*)
                                        FROM daily_logs
                                        WHERE user_id = u.user_id
                                    ),
                                    (
                                        SELECT COUNT(*)
                                        FROM symptoms s
                                            JOIN daily_logs l
                                                ON s.log_id = l.log_id
                                        WHERE l.user_id = u.user_id
                                    ),
                                    (
                                        SELECT COUNT(*)
                                        FROM cycle_predictions
                                        WHERE user_id = u.user_id
                                    )
                                FROM users u
                                WHERE u.user_id = ? AND (? = 0 OR u.user_id = ?)
                                """,
                                id,
                                scope,
                                scope);
                var r = p.executeQuery()) {
            if (!r.next()) return new int[4];
            return new int[] {r.getInt(1), r.getInt(2), r.getInt(3), r.getInt(4)};
        }
    }
}
