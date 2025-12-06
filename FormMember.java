import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.*;

// 1. Ubah extends JFrame menjadi JPanel
public class FormMember extends JPanel {

    // Konfigurasi Database
    static final String DB_URL = "jdbc:mysql://localhost:3306/db_gym";
    static final String USER = "root"; // Ganti jika username MySQL Anda berbeda
    static final String PASS = "";     // Isi password MySQL Anda jika ada

    // Komponen GUI
    private final JTextField txtNama, txtUsia, txtNomorTelepon;
    private final JTextArea txtAlamat, areaHasil;
    private final JButton btnSimpan, btnReset;

    public FormMember() {
        // Hapus JFrame setup karena ini panel
        setLayout(new BorderLayout());

        // Panel konten menggunakan absolute positioning seperti sebelumnya
        JPanel contentPanel = new JPanel(null);
        contentPanel.setPreferredSize(new Dimension(800, 700));

        // --- Inisialisasi Komponen ---
        int y_pos = 20;
        int y_spacing = 40;

        // Label dan Input Nama
        JLabel lblNama = new JLabel("Nama Member:");
        lblNama.setBounds(20, y_pos, 100, 25);
        contentPanel.add(lblNama);
        txtNama = new JTextField();
        txtNama.setBounds(120, y_pos, 335, 25);
        contentPanel.add(txtNama);
        y_pos += y_spacing;

        // Label dan Input Usia
        JLabel lblUsia = new JLabel("Usia:");
        lblUsia.setBounds(20, y_pos, 100, 25);
        contentPanel.add(lblUsia);
        txtUsia = new JTextField();
        txtUsia.setBounds(120, y_pos, 335, 25);
        contentPanel.add(txtUsia);
        y_pos += y_spacing;

        // Label dan Input Nomor Telepon (GANTI DARI PAKET)
        JLabel lblTelepon = new JLabel("Nomor Telepon:");
        lblTelepon.setBounds(20, y_pos, 100, 25);
        contentPanel.add(lblTelepon);
        txtNomorTelepon = new JTextField();
        txtNomorTelepon.setBounds(120, y_pos, 335, 25);
        contentPanel.add(txtNomorTelepon);
        y_pos += y_spacing;

        // Label dan Input Alamat (FIELD BARU)
        JLabel lblAlamat = new JLabel("Alamat:");
        lblAlamat.setBounds(20, y_pos, 100, 25);
        contentPanel.add(lblAlamat);
        txtAlamat = new JTextArea();
        // Menggunakan JScrollPane agar Alamat bisa digulir
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);
        scrollAlamat.setBounds(120, y_pos, 335, 60);
        contentPanel.add(scrollAlamat);
        y_pos += 80; // Penyesuaian jarak karena JTextArea lebih tinggi

        // Tombol Simpan
        btnSimpan = new JButton("Simpan Data");
        btnSimpan.setBounds(80, y_pos, 150, 30);
        contentPanel.add(btnSimpan);

        // Tombol Reset
        btnReset = new JButton("Reset Form");
        btnReset.setBounds(250, y_pos, 170, 30);
        contentPanel.add(btnReset);
        y_pos += 40;

        // Area Hasil/Log
        areaHasil = new JTextArea();
        JScrollPane scrollHasil = new JScrollPane(areaHasil);
        scrollHasil.setBounds(45, y_pos, 400, 120);
        areaHasil.setEditable(false);
        contentPanel.add(scrollHasil);

        // --- Event Handling ---

        // Event Simpan
        btnSimpan.addActionListener(e -> simpanData());

        // Event Reset
        btnReset.addActionListener(e -> resetForm());

        add(contentPanel, BorderLayout.CENTER);
    }

    // Logika Simpan Data ke Database
    private void simpanData() {
        String nama = txtNama.getText().trim();
        String nomorTelepon = txtNomorTelepon.getText().trim();
        String alamat = txtAlamat.getText().trim();
        int usia = 0;

        // 1. Validasi Input Kosong
        if (nama.isEmpty() || txtUsia.getText().trim().isEmpty() || nomorTelepon.isEmpty() || alamat.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            usia = Integer.parseInt(txtUsia.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Usia harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Simpan ke Database
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(
                // PERUBAHAN QUERY SQL: Ubah kolom `paket` menjadi `nomor_telepon` dan `alamat`
                "INSERT INTO member_gym (nama, usia, nomor_telepon, alamat) VALUES (?, ?, ?, ?)"
             )) {

            stmt.setString(1, nama);
            stmt.setInt(2, usia);
            // Tambahkan parameter baru
            stmt.setString(3, nomorTelepon);
            stmt.setString(4, alamat);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // Tampilkan hasil di JTextArea
                areaHasil.setText("REGISTRASI BERHASIL:\n");
                areaHasil.append("Nama: " + nama + "\n");
                areaHasil.append("Usia: " + usia + "\n");
                // Tampilkan data baru
                areaHasil.append("Nomor Telepon: " + nomorTelepon + "\n");
                areaHasil.append("Alamat: " + alamat + "\n");

                JOptionPane.showMessageDialog(this, "Member gym berhasil didaftarkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Gagal menyimpan ke database! Pastikan MySQL aktif dan konektor JDBC terpasang.\n" + ex.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    } // Penutup method simpanData()

    // Logika Reset Form
    private void resetForm() {
        txtNama.setText("");
        txtUsia.setText("");
        // Reset field baru
        txtNomorTelepon.setText("");
        txtAlamat.setText("");
        areaHasil.setText("");
    }

    public static void main(String[] args) {
        // Jalankan GUI di Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Form 1 - Registrasi Member Gym");
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.setContentPane(new FormMember());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}