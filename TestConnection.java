import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/belajar";
        String user = "root";
        String pass = "";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("✅ Koneksi ke MySQL berhasil!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

