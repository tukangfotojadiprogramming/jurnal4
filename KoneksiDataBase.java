import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KoneksiDataBase {
    private static final String dbName = "typing_dash";
    private static final String user = "root";
    private static final String pass = "";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/typing_dash";
    
    private static Connection connection;
    
    public static void initialize() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, user, pass);
            System.out.println("Database connected successfully!");
        } catch (Exception e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static Connection getConnection() {
        return connection;
    }
    
    public static int loginUser(String username, String password) {
        String query = "SELECT user_id FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public static boolean registerUser(String username, String password) {
        String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return false; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        
        String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement insertStmt = connection.prepareStatement(insertQuery)) {
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static boolean saveScore(int userId, double wpm, double accuracy, long timestamp) {
        String query = "INSERT INTO scores (user_id, wpm, accuracy, timestamp) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            pstmt.setDouble(2, wpm);
            pstmt.setDouble(3, accuracy);
            pstmt.setTimestamp(4, new Timestamp(timestamp));
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static List<Object[]> getLeaderboard() {
        List<Object[]> leaderboard = new ArrayList<>();
        String query = "SELECT u.username, s.wpm, s.accuracy, s.timestamp " +
                       "FROM scores s JOIN users u ON s.user_id = u.user_id " +
                       "ORDER BY s.wpm DESC LIMIT 10";
        try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getString("username");
                row[1] = rs.getDouble("wpm");
                row[2] = rs.getDouble("accuracy");
                row[3] = rs.getTimestamp("timestamp");
                leaderboard.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaderboard;
    }
    
    public static List<String> fetchData() {
        List<String> soalList = new ArrayList<>();
        String query = "SELECT data FROM soal";
        try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                soalList.add(rs.getString("data"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return soalList;
    }
    
    public static List<String> getSoal() {
        return fetchData();
    }
}