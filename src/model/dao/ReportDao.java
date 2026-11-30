package model.dao;

import model.entity.ReportData;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * ReportDao.java
 *
 * Contains the SQL for User Activity, Cycle Regularity, Monthly Symptom and Prediction Accuracy
 * reports. It applies date and ownership filters, calculates aggregates and converts results into
 * ReportData.
 */
public final class ReportDao {
    // Read SQL column labels and cell values into a report table without depending on Swing.
    private ReportData result(PreparedStatement p) throws SQLException {
        try (ResultSet r = p.executeQuery()) {
            ResultSetMetaData meta = r.getMetaData();
            // SQL columns are numbered from 1, while Java arrays start at 0.
            int n = meta.getColumnCount();
            String[] columns = new String[n];
            for (int i = 0; i < n; i++) columns[i] = meta.getColumnLabel(i + 1);
            List<Object[]> rows = new ArrayList<>();
            while (r.next()) {
                Object[] row = new Object[n];
                for (int i = 0; i < n; i++) row[i] = r.getObject(i + 1);
                rows.add(row);
            }
            return new ReportData(columns, rows);
        }
    }

    // Count logs within the selected month; LEFT JOIN keeps users who have zero logs.
    public ReportData activity(
            Connection c, int scope, Integer owner, LocalDate from, LocalDate until)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        SELECT u.user_id AS 'User ID', u.name AS 'Name', COUNT(l.log_id) AS 'Daily logs'
                        FROM users u
                        LEFT JOIN daily_logs l
                            ON l.user_id = u.user_id
                            AND l.log_date >= ?
                            AND l.log_date < ?
                        WHERE (? = 0 OR u.user_id = ?) AND (? IS NULL OR u.user_id = ?)
                        GROUP BY u.user_id, u.name
                        ORDER BY u.user_id
                        """,
                        from,
                        until,
                        scope,
                        scope,
                        owner,
                        owner)) {
            return result(p);
        }
    }

    // Summarize completed lengths by cycle start date; SQL aggregates ignore NULL lengths.
    public ReportData regularity(
            Connection c, int scope, Integer owner, LocalDate from, LocalDate until)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        SELECT
                            u.user_id AS 'User ID',
                            u.name AS 'Name',
                            COUNT(c.cycle_length) AS 'Completed cycles',
                            ROUND(AVG(c.cycle_length), 1) AS 'Mean days',
                            MIN(c.cycle_length) AS 'Shortest',
                            MAX(c.cycle_length) AS 'Longest'
                        FROM users u
                        LEFT JOIN cycles c
                            ON c.user_id = u.user_id
                            AND c.start_date >= ?
                            AND c.start_date < ?
                        WHERE (? = 0 OR u.user_id = ?) AND (? IS NULL OR u.user_id = ?)
                        GROUP BY u.user_id, u.name
                        ORDER BY u.user_id
                        """,
                        from,
                        until,
                        scope,
                        scope,
                        owner,
                        owner)) {
            return result(p);
        }
    }

    // Start with every allowed symptom type so absent symptoms still appear with count zero.
    public ReportData symptoms(
            Connection c, int scope, Integer owner, LocalDate from, LocalDate until)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        """
                        WITH types AS (
                            SELECT 'cramps' AS symptom_type
                            UNION ALL SELECT 'headache'
                            UNION ALL SELECT 'bloating'
                            UNION ALL SELECT 'fatigue'
                            UNION ALL SELECT 'nausea'
                            UNION ALL SELECT 'backache'
                        ),
                        totals AS (
                            SELECT s.symptom_type, COUNT(s.symptom_id) AS occurrences, AVG(s.severity) AS mean_severity
                            FROM symptoms s
                            JOIN daily_logs l
                                ON l.log_id = s.log_id
                            WHERE l.log_date >= ?
                                AND l.log_date < ?
                                AND (? = 0 OR l.user_id = ?)
                                AND (? IS NULL OR l.user_id = ?)
                            GROUP BY s.symptom_type
                        )
                        SELECT
                            t.symptom_type AS 'Symptom',
                            COALESCE(a.occurrences, 0) AS 'Occurrences',
                            ROUND(a.mean_severity, 1) AS 'Mean severity'
                        FROM types t
                        LEFT JOIN totals a
                            ON a.symptom_type = t.symptom_type
                        ORDER BY t.symptom_type
                        """,
                        from,
                        until,
                        scope,
                        scope,
                        owner,
                        owner)) {
            return result(p);
        }
    }

    // Filter the prediction year first, but search actual cycles across ALL years.
    // ranked orders eligible matches by error, start date and ID; classified keeps the best match
    // and assigns its status.
    private static final String MATCHING =
            """
            WITH ranked AS (
                SELECT
                    p.*,
                    c.cycle_id,
                    c.start_date AS actual_start,
                    ABS(DATEDIFF(c.start_date, p.predicted_period_start)) AS day_error,
                    ROW_NUMBER() OVER (
                        PARTITION BY p.prediction_id
                        ORDER BY ABS(DATEDIFF(c.start_date, p.predicted_period_start)), c.start_date, c.cycle_id
                    ) AS rn
                FROM cycle_predictions p
                LEFT JOIN cycles c
                    ON c.user_id = p.user_id
                    AND c.start_date > p.prediction_date
                    AND DATEDIFF(c.start_date, p.predicted_period_start) BETWEEN -14 AND 14
                WHERE p.prediction_date >= ?
                    AND p.prediction_date < ?
                    AND (? = 0 OR p.user_id = ?)
                    AND (? IS NULL OR p.user_id = ?)
            ),
            classified AS (
                SELECT
                    ranked.*,
                    CASE
                        WHEN cycle_id IS NOT NULL THEN 'Matched'
                        WHEN DATEDIFF(?, predicted_period_start) <= 14 THEN 'Pending'
                        ELSE 'Not matched'
                    END AS status
                FROM ranked
                WHERE rn = 1
            )
            """;

    // Group classified estimates by user; NULL errors keep unmatched estimates out of the mean.
    public ReportData accuracy(
            Connection c,
            int scope,
            Integer owner,
            LocalDate from,
            LocalDate until,
            LocalDate today)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        MATCHING
                                + """
                                SELECT
                                    u.user_id AS 'User ID',
                                    u.name AS 'Name',
                                    COUNT(p.prediction_id) AS 'Total',
                                    COALESCE(SUM(p.status = 'Matched'), 0) AS 'Matched',
                                    COALESCE(SUM(p.status = 'Pending'), 0) AS 'Pending',
                                    COALESCE(SUM(p.status = 'Not matched'), 0) AS 'Not matched',
                                    ROUND(AVG(p.day_error), 1) AS 'Mean error days'
                                FROM users u
                                LEFT JOIN classified p
                                    ON p.user_id = u.user_id
                                WHERE (? = 0 OR u.user_id = ?) AND (? IS NULL OR u.user_id = ?)
                                GROUP BY u.user_id, u.name
                                ORDER BY u.user_id
                                """,
                        from,
                        until,
                        scope,
                        scope,
                        owner,
                        owner,
                        today,
                        scope,
                        scope,
                        owner,
                        owner)) {
            return result(p);
        }
    }

    // Return each estimate and its chosen match so the summary can be inspected row by row.
    public ReportData accuracyDetails(
            Connection c,
            int scope,
            Integer owner,
            LocalDate from,
            LocalDate until,
            LocalDate today)
            throws SQLException {
        try (var p =
                Jdbc.statement(
                        c,
                        MATCHING
                                + """
                                SELECT
                                    prediction_id AS 'Prediction ID',
                                    user_id AS 'User ID',
                                    prediction_date AS 'Prediction date',
                                    predicted_period_start AS 'Estimate start',
                                    predicted_period_end AS 'Estimate end',
                                    cycle_id AS 'Matched cycle ID',
                                    actual_start AS 'Actual start',
                                    status AS 'Status',
                                    day_error AS 'Error days'
                                FROM classified
                                ORDER BY user_id, prediction_id
                                """,
                        from,
                        until,
                        scope,
                        scope,
                        owner,
                        owner,
                        today)) {
            return result(p);
        }
    }
}
