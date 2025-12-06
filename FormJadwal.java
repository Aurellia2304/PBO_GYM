import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormJadwal extends JPanel {

    static final String DB_URL = "jdbc:mysql://localhost:3306/db_gym";
    static final String USER = "root";
    static final String PASS = "";

    private final JTextField txtID, txtNamaKelas, txtHari, txtJam;
    private final JComboBox<String> cbInstruktur;
    private final JButton btnSimpan, btnUpdate, btnDelete, btnReset;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final Map<String, Integer> instrukturMap = new HashMap<>();

    public FormJadwal() {
        setLayout(new BorderLayout());
 
        JPanel pInput = new JPanel(new GridLayout(4, 2, 10, 10));
        pInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        txtID = new JTextField();
        txtNamaKelas = new JTextField();
        txtHari = new JTextField();
        txtJam = new JTextField();
        cbInstruktur = new JComboBox<>();

        pInput.add(new JLabel("Nama Kelas:")); pInput.add(txtNamaKelas);
        pInput.add(new JLabel("Hari:")); pInput.add(txtHari);
        pInput.add(new JLabel("Jam Kelas (HH:MM):")); pInput.add(txtJam);
        pInput.add(new JLabel("Instruktur:")); pInput.add(cbInstruktur);

        JPanel pButton = new JPanel();
        btnSimpan = new JButton("Simpan");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnReset = new JButton("Reset Form");
        pButton.add(btnSimpan);
        pButton.add(btnUpdate);
        pButton.add(btnDelete);
        pButton.add(btnReset);

        JPanel pTop = new JPanel(new BorderLayout());
        pTop.add(pInput, BorderLayout.CENTER);
        pTop.add(pButton, BorderLayout.SOUTH);
        
        add(pTop, BorderLayout.NORTH);

        String[] columnNames = {"ID Kelas", "Nama Kelas", "Hari", "Jam", "Instruktur"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        btnReset.addActionListener(e -> resetForm());
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilDataKeForm();
            }
        });
        
        loadInstrukturData();
        loadJadwalData();
    }
    
    private void loadInstrukturData() {
        instrukturMap.clear();
        cbInstruktur.removeAllItems();
        String sql = "SELECT id_instruktur, nama FROM instruktur_gym";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nama = rs.getString("nama");
                int id = rs.getInt("id_instruktur");
                instrukturMap.put(nama, id);
                cbInstruktur.addItem(nama);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat instruktur: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadJadwalData() {
        tableModel.setRowCount(0);
        String sql = "SELECT jk.id_kelas, jk.nama_kelas, jk.hari, jk.jam_kelas, ig.nama AS nama_instruktur " +
                     "FROM jadwal_kelas jk JOIN instruktur_gym ig ON jk.id_instruktur = ig.id_instruktur";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id_kelas"));
                row.add(rs.getString("nama_kelas"));
                row.add(rs.getString("hari"));
                
                Time dbTime = rs.getTime("jam_kelas");
                if (dbTime != null) {
                    row.add(timeFormat.format(dbTime));
                } else {
                    row.add("");
                }
                
                row.add(rs.getString("nama_instruktur"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat jadwal: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Fungsi validasi dasar (Empty Check)
    private boolean validateEmptyInput(String namaKelas, String hari, String jam) {
        if (namaKelas.isEmpty() || hari.isEmpty() || jam.isEmpty() || cbInstruktur.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean validateTimeFormat(String jam) {
        if (!jam.matches("([01]?[0-9]|2[0-3]):[0-5][0-9]")) {
            JOptionPane.showMessageDialog(this, 
                "Format jam salah! Gunakan format HH:MM (Contoh: 09:30 atau 14:00)", 
                "Error Validasi", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    private void simpanData() {
        String namaKelas = txtNamaKelas.getText().trim();
        String hari = txtHari.getText().trim();
        String jamInput = txtJam.getText().trim();
        String namaInstruktur = (String) cbInstruktur.getSelectedItem();
        
        if (!validateEmptyInput(namaKelas, hari, jamInput)) return;
        if (!validateTimeFormat(jamInput)) return;
        
        String jamUntukDB = jamInput + ":00";
        
        int idInstruktur = instrukturMap.get(namaInstruktur);
        
        String sql = "INSERT INTO jadwal_kelas (nama_kelas, hari, jam_kelas, id_instruktur) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, namaKelas);
            stmt.setString(2, hari);
            stmt.setString(3, jamUntukDB);
            stmt.setInt(4, idInstruktur);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Jadwal berhasil disimpan!");
            loadJadwalData(); 
            resetForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void tampilDataKeForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            txtID.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtNamaKelas.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtHari.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtJam.setText(tableModel.getValueAt(selectedRow, 3).toString());
            cbInstruktur.setSelectedItem(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }
    
    private void resetForm() {
        txtID.setText("");
        txtNamaKelas.setText("");
        txtHari.setText("");
        txtJam.setText("");
        cbInstruktur.setSelectedIndex(-1);
        table.clearSelection();
    }
    
    private void updateData() {
        if (txtID.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih data untuk diupdate!", "Peringatan", JOptionPane.WARNING_MESSAGE); return; }
        
        String id = txtID.getText();
        String namaKelas = txtNamaKelas.getText().trim();
        String hari = txtHari.getText().trim();
        String jamInput = txtJam.getText().trim();
        String namaInstruktur = (String) cbInstruktur.getSelectedItem();
        
        if (!validateEmptyInput(namaKelas, hari, jamInput)) return;
        if (!validateTimeFormat(jamInput)) return;
        
        String jamUntukDB = jamInput + ":00";
        
        int idInstruktur = instrukturMap.get(namaInstruktur);
        
        String sql = "UPDATE jadwal_kelas SET nama_kelas=?, hari=?, jam_kelas=?, id_instruktur=? WHERE id_kelas=?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, namaKelas);
            stmt.setString(2, hari);
            stmt.setString(3, jamUntukDB);
            stmt.setInt(4, idInstruktur);
            stmt.setInt(5, Integer.parseInt(id));
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Jadwal berhasil diupdate!");
            loadJadwalData();
            resetForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteData() {
        if (txtID.getText().isEmpty()) { JOptionPane.showMessageDialog(this, "Pilih data untuk dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE); return; }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM jadwal_kelas WHERE id_kelas=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, Integer.parseInt(txtID.getText()));
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                loadJadwalData();
                resetForm();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Test Panel Jadwal");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setSize(800, 500);
            f.add(new FormJadwal());
            f.setVisible(true);
        });
    }
}