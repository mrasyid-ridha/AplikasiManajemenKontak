package aplikasimanajemenkontak;

import aplikasimanajemenkontak.database.KoneksiDatabase;

public class AplikasiManajemenKontak {
    public static void main(String[] args) {
        // Tes koneksi database
       KoneksiDatabase.getConnection();
    }
}

