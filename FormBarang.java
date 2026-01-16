import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class FormBarang extends JFrame {

    JLabel labelKode, labelNama, labelHarga, labelStok;
    JTextField txtKode, txtNama, txtHarga, txtStok;
    JButton btnSimpan, btnReset, btnEdit, btnHapus;
    JTable tabelBarang;
    DefaultTableModel tableModel;
    JScrollPane scrollPane;

    // ===== CONSTRUCTOR =====
    public FormBarang() {
        setTitle("Form Data Barang");
        setSize(520, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);

        // Kode
        labelKode = new JLabel("Kode Barang:");
        labelKode.setBounds(20, 20, 120, 25);
        add(labelKode);

        txtKode = new JTextField();
        txtKode.setBounds(150, 20, 320, 25);
        add(txtKode);

        // Nama
        labelNama = new JLabel("Nama Barang:");
        labelNama.setBounds(20, 60, 120, 25);
        add(labelNama);

        txtNama = new JTextField();
        txtNama.setBounds(150, 60, 320, 25);
        add(txtNama);

        // Harga
        labelHarga = new JLabel("Harga:");
        labelHarga.setBounds(20, 100, 120, 25);
        add(labelHarga);

        txtHarga = new JTextField();
        txtHarga.setBounds(150, 100, 320, 25);
        add(txtHarga);

        // Stok
        labelStok = new JLabel("Stok:");
        labelStok.setBounds(20, 140, 120, 25);
        add(labelStok);

        txtStok = new JTextField();
        txtStok.setBounds(150, 140, 320, 25);
        add(txtStok);

        // ===== TOMBOL =====
        btnSimpan = new JButton("SIMPAN");
        btnSimpan.setBounds(20, 180, 100, 30);
        add(btnSimpan);

        btnReset = new JButton("RESET");
        btnReset.setBounds(130, 180, 100, 30);
        add(btnReset);

        btnEdit = new JButton("EDIT");
        btnEdit.setBounds(240, 180, 100, 30);
        add(btnEdit);

        btnHapus = new JButton("HAPUS");
        btnHapus.setBounds(350, 180, 100, 30);
        add(btnHapus);

        // ===== TABEL =====
        tableModel = new DefaultTableModel();
        tableModel.addColumn("Kode");
        tableModel.addColumn("Nama");
        tableModel.addColumn("Harga");
        tableModel.addColumn("Stok");

        tabelBarang = new JTable(tableModel);
        scrollPane = new JScrollPane(tabelBarang);
        scrollPane.setBounds(20, 230, 450, 330);
        add(scrollPane);

        // ===== EVENT =====
        btnSimpan.addActionListener(e -> simpanData());
        btnReset.addActionListener(e -> kosongkanForm());
        btnEdit.addActionListener(e -> editData());
        btnHapus.addActionListener(e -> hapusData());

        tabelBarang.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = tabelBarang.getSelectedRow();

                txtKode.setText(tableModel.getValueAt(baris, 0).toString());
                txtNama.setText(tableModel.getValueAt(baris, 1).toString());
                txtHarga.setText(tableModel.getValueAt(baris, 2).toString());
                txtStok.setText(tableModel.getValueAt(baris, 3).toString());

                txtKode.setEditable(false);
                btnSimpan.setEnabled(false);
            }
        });

        loadData();
    }

    // ===== SIMPAN =====
    private void simpanData() {
        try {
            String sql = "INSERT INTO barang VALUES (?, ?, ?, ?)";
            Connection conn = Koneksi.getKoneksi();
            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, txtKode.getText());
            pst.setString(2, txtNama.getText());
            pst.setInt(3, Integer.parseInt(txtHarga.getText()));
            pst.setInt(4, Integer.parseInt(txtStok.getText()));

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data berhasil disimpan");
            loadData();
            kosongkanForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
        }
    }

    // ===== EDIT =====
    private void editData() {
        try {
            String sql = "UPDATE barang SET nama=?, harga=?, stok=? WHERE kode=?";
            Connection conn = Koneksi.getKoneksi();
            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, txtNama.getText());
            pst.setInt(2, Integer.parseInt(txtHarga.getText()));
            pst.setInt(3, Integer.parseInt(txtStok.getText()));
            pst.setString(4, txtKode.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data berhasil diubah");
            loadData();
            kosongkanForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal edit: " + e.getMessage());
        }
    }

    // ===== HAPUS =====
    private void hapusData() {
        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM barang WHERE kode=?";
                Connection conn = Koneksi.getKoneksi();
                PreparedStatement pst = conn.prepareStatement(sql);

                pst.setString(1, txtKode.getText());
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "Data berhasil dihapus");
                loadData();
                kosongkanForm();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + e.getMessage());
            }
        }
    }

    // ===== LOAD DATA =====
    private void loadData() {
        tableModel.setRowCount(0);
        try {
            String sql = "SELECT * FROM barang";
            Connection conn = Koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("kode"),
                    rs.getString("nama"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load: " + e.getMessage());
        }
    }

    // ===== RESET FORM =====
    private void kosongkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");

        txtKode.setEditable(true);
        btnSimpan.setEnabled(true);
        txtKode.requestFocus();
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        new FormBarang().setVisible(true);
    }
}
