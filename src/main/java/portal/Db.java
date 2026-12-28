package portal;

import java.sql.*;
import java.util.*;

final class Db {
    static Connection open() throws SQLException {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new SQLException(e); }
        return DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    }

    static int update(String sql, Object... args) throws SQLException {
        try (Connection c = open(); PreparedStatement p = prepare(c, sql, args)) {
            return p.executeUpdate();
        }
    }

    static List<Map<String, Object>> query(String sql, Object... args) throws SQLException {
        try (Connection c = open(); PreparedStatement p = prepare(c, sql, args); ResultSet r = p.executeQuery()) {
            List<Map<String, Object>> rows = new ArrayList<>();
            ResultSetMetaData m = r.getMetaData();
            while (r.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= m.getColumnCount(); i++) row.put(m.getColumnLabel(i), r.getObject(i));
                rows.add(row);
            }
            return rows;
        }
    }

    private static PreparedStatement prepare(Connection c, String sql, Object[] args) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
        return p;
    }

    static void createTables() throws SQLException {
        update("CREATE TABLE IF NOT EXISTS users(username VARCHAR(50) PRIMARY KEY, password VARCHAR(200) NOT NULL,"
             + " role VARCHAR(10) NOT NULL, name VARCHAR(100) NOT NULL, email VARCHAR(100) NOT NULL)");
        update("CREATE TABLE IF NOT EXISTS jobs(id INT AUTO_INCREMENT PRIMARY KEY, employer VARCHAR(50) NOT NULL,"
             + " title VARCHAR(100) NOT NULL, description VARCHAR(500), location VARCHAR(100), salary INT, vacancies INT)");
        update("CREATE TABLE IF NOT EXISTS applications(id INT AUTO_INCREMENT PRIMARY KEY, job_id INT NOT NULL,"
             + " applicant VARCHAR(50) NOT NULL, iv_date DATE, iv_time VARCHAR(20), iv_place VARCHAR(100), UNIQUE(job_id, applicant))");
    }
}
