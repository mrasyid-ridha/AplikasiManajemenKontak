package aplikasimanajemenkontak.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDatabase {
    private static Connection conn;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                String url = "jdbc:sqlite:src/aplikasimanajemenkontak/database/kontak.db";
                conn = DriverManager.getConnection(url);
                System.out.println("Koneksi ke database berhasil!");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return conn;
    }
}
