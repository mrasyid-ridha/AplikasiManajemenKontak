import aplikasimanajemenkontak.database.KoneksiDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;

public class FrmKontak extends javax.swing.JFrame {

    public FrmKontak() {
    initComponents();
    tampilData(); 

    btnTambah.addActionListener(e -> tambahKontak());
    btnEdit.addActionListener(e -> editKontak());
    btnHapus.addActionListener(e -> hapusKontak());
    btnCari.addActionListener(e -> cariKontak());
    btnEkspor.addActionListener(e -> eksporCSV());
    btnImpor.addActionListener(e -> imporCSV());

    cmbKategori.addItemListener(e -> {
        if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) tampilData();
    });
}

private void formWindowOpened(java.awt.event.WindowEvent evt) {                                
    tampilData();
    clearInput();
}

    private void tampilData() {
        try {
            Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
            String sql = "SELECT * FROM kontak";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Nama");
            model.addColumn("Telepon");
            model.addColumn("Kategori");

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("telepon"),
                    rs.getString("kategori")
                });
            }

            tblKontak.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void tambahKontak() {
        String nama = txtNama.getText();
        String telepon = txtTelepon.getText();
        String kategori = (String) cmbKategori.getSelectedItem();

        if (nama.isEmpty() || telepon.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Nama dan telepon wajib diisi!");
            return;
        }
        if (!telepon.matches("\\d{10,13}")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Nomor telepon harus angka (10-13 digit)");
            return;
        }

        try {
            Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
            String sql = "INSERT INTO kontak (nama, telepon, kategori) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, telepon);
            ps.setString(3, kategori);
            ps.executeUpdate();

            javax.swing.JOptionPane.showMessageDialog(this, "Kontak berhasil ditambahkan!");
            tampilData();
            clearInput();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void clearInput() {
        txtNama.setText("");
        txtTelepon.setText("");
        cmbKategori.setSelectedIndex(0);
    }
    private void editKontak() {
    int row = tblKontak.getSelectedRow();
    if (row == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Pilih kontak yang ingin diedit!");
        return;
    }

    int id = (int) tblKontak.getValueAt(row, 0);
    String nama = txtNama.getText();
    String telepon = txtTelepon.getText();
    String kategori = (String) cmbKategori.getSelectedItem();

    try {
        Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
        String sql = "UPDATE kontak SET nama=?, telepon=?, kategori=? WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, nama);
        ps.setString(2, telepon);
        ps.setString(3, kategori);
        ps.setInt(4, id);
        ps.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Kontak berhasil diperbarui!");
        tampilData();
        clearInput();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
private void hapusKontak() {
    int row = tblKontak.getSelectedRow();
    if (row == -1) return;
    
    int id = (int) tblKontak.getValueAt(row, 0);
    try {
        Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
        String sql = "DELETE FROM kontak WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);
        ps.executeUpdate();
        javax.swing.JOptionPane.showMessageDialog(this, "Kontak berhasil dihapus!");
        tampilData();
    } catch (Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + e.getMessage());
    }
}

private void cariKontak() {
    try {
        Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
        String sql = "SELECT * FROM kontak WHERE nama LIKE ? OR telepon LIKE ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "%" + txtCari.getText() + "%");
        ps.setString(2, "%" + txtCari.getText() + "%");
        ResultSet rs = ps.executeQuery();

        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Nama");
        model.addColumn("Telepon");
        model.addColumn("Kategori");
        
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("id"), rs.getString("nama"), rs.getString("telepon"), rs.getString("kategori")
            });
        }
        tblKontak.setModel(model);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

  private void eksporCSV() {
    try (java.io.FileWriter fw = new java.io.FileWriter("kontak.csv")) {
        Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM kontak");
        fw.write("ID,Nama,Telepon,Kategori\n");
        while (rs.next()) {
            fw.write(rs.getInt("id") + "," + rs.getString("nama") + "," +
                     rs.getString("telepon") + "," + rs.getString("kategori") + "\n");
        }
        fw.flush();
        javax.swing.JOptionPane.showMessageDialog(this, "Data berhasil diekspor ke kontak.csv");
    } catch (Exception e) {
        e.printStackTrace();
    }
}

  private void imporCSV() {
    try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader("kontak.csv"))) {
        String line;
        br.readLine(); // lewati header
        Connection conn = aplikasimanajemenkontak.database.KoneksiDatabase.getConnection();
        String sql = "INSERT INTO kontak (nama, telepon, kategori) VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            ps.setString(1, data[1]);
            ps.setString(2, data[2]);
            ps.setString(3, data[3]);
            ps.executeUpdate();
        }
        javax.swing.JOptionPane.showMessageDialog(this, "Data berhasil diimpor dari kontak.csv");
        tampilData();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmKontak.class.getName());

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNama = new javax.swing.JLabel();
        lblTelepon = new javax.swing.JLabel();
        lblKategori = new javax.swing.JLabel();
        lblCari = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        txtTelepon = new javax.swing.JTextField();
        txtCari = new javax.swing.JTextField();
        cmbKategori = new javax.swing.JComboBox<>();
        btnTambah = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        btnCari = new javax.swing.JButton();
        btnEkspor = new javax.swing.JButton();
        btnImpor = new javax.swing.JButton();
        scrollTabel = new javax.swing.JScrollPane();
        tblKontak = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblNama.setText("Nama");

        lblTelepon.setText("Telepon");

        lblKategori.setText("Kategori");

        lblCari.setText("Cari");

        cmbKategori.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "\"-- Pilih Kategori --\"", "Keluarga", "Teman", "Kerja" }));

        btnTambah.setText("Tambah");

        btnEdit.setText("Edit");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setText("Hapus");

        btnCari.setText("Cari");

        btnEkspor.setText("Ekspor");

        btnImpor.setText("Impor");

        tblKontak.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nama", "Telepon", "Kategori"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblKontak.setRowHeight(25);
        tblKontak.setShowGrid(true);
        scrollTabel.setViewportView(tblKontak);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollTabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(lblKategori, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 60, Short.MAX_VALUE)
                            .addComponent(lblTelepon, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblNama, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtNama, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE)
                                    .addComponent(txtTelepon)
                                    .addComponent(txtCari)
                                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(5, 5, 5)
                                        .addComponent(btnTambah)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnEdit)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnHapus))
                                    .addGroup(layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnCari))))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(btnEkspor)
                                .addGap(137, 137, 137)
                                .addComponent(btnImpor)))))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNama)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTelepon)
                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategori)
                    .addComponent(cmbKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTambah)
                    .addComponent(btnEdit)
                    .addComponent(btnHapus))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCari)
                    .addComponent(btnCari))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollTabel, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEkspor)
                    .addComponent(btnImpor))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmKontak().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnEkspor;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnImpor;
    private javax.swing.JButton btnTambah;
    private javax.swing.JComboBox<String> cmbKategori;
    private javax.swing.JLabel lblCari;
    private javax.swing.JLabel lblKategori;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblTelepon;
    private javax.swing.JScrollPane scrollTabel;
    private javax.swing.JTable tblKontak;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtTelepon;
    // End of variables declaration//GEN-END:variables
}
