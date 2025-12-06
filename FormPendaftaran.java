import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormPendaftaran extends JPanel {

    static final String DB_URL = "jdbc:mysql://localhost:3306/db_gym";
    static final String USER = "root";
    static final String PASS = "";
    private final JTextField txtID, txtTglDaftar;
    private final JComboBox<String> cbMember, cbKelas;
    private final JTextArea txtCatatan;
    private final JButton btnSimpan, btnDelete, btnReset, btnRefresh;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final Map<String, Integer> memberMap = new HashMap<>();
    private final Map<String, Integer> kelasMap = new HashMap<>();

    public FormPendaftaran() {
        setLayout(new BorderLayout());
        JPanel pInput = new JPanel(new GridLayout(5, 2, 10, 10));
        pInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtID = new JTextField();
        cbMember = new JComboBox<>();
        cbKelas = new JComboBox<>();
        txtTglDaftar = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date())); 
        txtCatatan = new JTextArea(3, 20);
        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);

        pInput.add(new JLabel("Member:")); pInput.add(cbMember);
        pInput.add(new JLabel("Kelas:")); pInput.add(cbKelas);
        pInput.add(new JLabel("Tanggal Daftar (YYYY-MM-DD):")); pInput.add(txtTglDaftar);
        pInput.add(new JLabel("Catatan:")); pInput.add(scrollCatatan);
        pInput.add(new JLabel("")); pInput.add(new JLabel("")); 

        // --- Panel Tombol ---
        JPanel pButton = new JPanel();
        btnSimpan = new JButton("Daftar");
        btnDelete = new JButton("Hapus");
        btnReset = new JButton("Reset Form");
        btnRefresh = new JButton("Refresh Data");
        
        pButton.add(btnSimpan);
        pButton.add(btnDelete);
        pButton.add(btnReset);
        pButton.add(btnRefresh);

        JPanel pTop = new JPanel(new BorderLayout());
        pTop.add(pInput, BorderLayout.CENTER);
        pTop.add(pButton, BorderLayout.SOUTH);
        add(pTop, BorderLayout.NORTH);

        String[] columnNames = {"ID Daftar", "ID Member", "Nama Member", "Kelas", "Tanggal Daftar", "Catatan"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanData());
        btnDelete.addActionListener(e -> deleteData());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> refreshData());

        refreshData(); 
    }

    private void refreshData() {
        resetForm();
        loadComboBoxData();
        loadPendaftaranData();
    }

    private void loadComboBoxData() {
        memberMap.clear();
        cbMember.removeAllItems();
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_member, nama FROM member_gym")) {
            while (rs.next()) {
                String nama = rs.getString("nama");
                memberMap.put(nama, rs.getInt("id_member"));
                cbMember.addItem(nama);
            }
        } catch (SQLException ex) { 
            JOptionPane.showMessageDialog(this, "Gagal memuat Member: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }

        kelasMap.clear();
        cbKelas.removeAllItems();
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_kelas, nama_kelas FROM jadwal_kelas")) {
            while (rs.next()) {
                String namaKelas = rs.getString("nama_kelas");
                kelasMap.put(namaKelas, rs.getInt("id_kelas"));
                cbKelas.addItem(namaKelas);
            }
        } catch (SQLException ex) { 
            JOptionPane.showMessageDialog(this, "Gagal memuat Kelas: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadPendaftaranData() {
        tableModel.setRowCount(0);
        String sql = "SELECT pk.id_pendaftaran, pk.id_member, mg.nama AS nama_member, jk.nama_kelas, pk.tanggal_daftar, pk.catatan " +
            "FROM pendaftaran_kelas pk " +
            "JOIN member_gym mg ON pk.id_member = mg.id_member " +
            "JOIN jadwal_kelas jk ON pk.id_kelas = jk.id_kelas";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id_pendaftaran"));
                row.add(rs.getInt("id_member"));
                row.add(rs.getString("nama_member"));
                row.add(rs.getString("nama_kelas"));
                row.add(rs.getDate("tanggal_daftar"));
                row.add(rs.getString("catatan"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pendaftaran: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void simpanData() {
        String namaMember = (String) cbMember.getSelectedItem();
        String namaKelas = (String) cbKelas.getSelectedItem();
        String tglDaftar = txtTglDaftar.getText().trim();
        String catatan = txtCatatan.getText().trim();

        if (namaMember == null || namaKelas == null || tglDaftar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Member, Kelas, dan Tanggal wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!memberMap.containsKey(namaMember) || !kelasMap.containsKey(namaKelas)) {
             JOptionPane.showMessageDialog(this, "Data Member atau Kelas tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int idMember = memberMap.get(namaMember);
        int idKelas = kelasMap.get(namaKelas);

        String sql = "INSERT INTO pendaftaran_kelas (id_member, id_kelas, tanggal_daftar, catatan) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, idMember);
            stmt.setInt(2, idKelas);
            stmt.setString(3, tglDaftar);
            stmt.setString(4, catatan);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Pendaftaran berhasil disimpan!");
            refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteData() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel untuk dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String idDaftar = tableModel.getValueAt(selectedRow, 0).toString();
            String sql = "DELETE FROM pendaftaran_kelas WHERE id_pendaftaran=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, Integer.parseInt(idDaftar));
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                refreshData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        txtID.setText("");
        if (cbMember.getItemCount() > 0) cbMember.setSelectedIndex(0); else cbMember.setSelectedIndex(-1);
        if (cbKelas.getItemCount() > 0) cbKelas.setSelectedIndex(0); else cbKelas.setSelectedIndex(-1);
        txtTglDaftar.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        txtCatatan.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Form 4 - Pendaftaran Kelas Gym");
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.setContentPane(new FormPendaftaran());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}