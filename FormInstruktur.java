import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormInstruktur extends JPanel {

    static final String DB_URL = "jdbc:mysql://localhost:3306/db_gym";
    static final String USER = "root";
    static final String PASS = "";

    private final JTextField txtID, txtNama, txtUsia, txtKeahlian, txtTelepon;
    private final JButton btnSimpan, btnUpdate, btnDelete, btnReset;
    private final JTable table;
    private final DefaultTableModel tableModel;

    public FormInstruktur() {
        setLayout(new BorderLayout());

        JPanel pInput = new JPanel(new GridLayout(4, 2, 10, 10));
        pInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        txtID = new JTextField();
        txtNama = new JTextField();
        txtUsia = new JTextField();
        txtKeahlian = new JTextField();
        txtTelepon = new JTextField();

        pInput.add(new JLabel("Nama:")); pInput.add(txtNama);
        pInput.add(new JLabel("Usia:")); pInput.add(txtUsia);
        pInput.add(new JLabel("Keahlian:")); pInput.add(txtKeahlian);
        pInput.add(new JLabel("Nomor Telepon:")); pInput.add(txtTelepon);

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

        String[] columnNames = {"ID", "Nama", "Usia", "Keahlian", "Telepon"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tampilDataKeForm();
            }
        });

        loadDataInstruktur();
    }

    private void refreshForm() {
        resetForm();
        loadDataInstruktur();
    }
    
    private boolean validateInput(String nama, String usiaStr) {
        if (nama.isEmpty() || usiaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan usia wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Integer.valueOf(usiaStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Usia harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void simpanData() {
        String nama = txtNama.getText().trim();
        String usiaStr = txtUsia.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String telepon = txtTelepon.getText().trim();

        if (!validateInput(nama, usiaStr)) return;

        String sql = "INSERT INTO instruktur_gym (nama, usia, keahlian, nomor_telepon) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nama);
            stmt.setInt(2, Integer.parseInt(usiaStr));
            stmt.setString(3, keahlian);
            stmt.setString(4, telepon);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");
            refreshForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataInstruktur() {
        tableModel.setRowCount(0);
        String sql = "SELECT * FROM instruktur_gym";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id_instruktur"));
                row.add(rs.getString("nama"));
                row.add(rs.getInt("usia"));
                row.add(rs.getString("keahlian"));
                row.add(rs.getString("nomor_telepon"));
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void tampilDataKeForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            txtID.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtNama.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtUsia.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtKeahlian.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtTelepon.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    private void updateData() {
        if (txtID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel untuk diupdate!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = txtID.getText();
        String nama = txtNama.getText().trim();
        String usiaStr = txtUsia.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String telepon = txtTelepon.getText().trim();

        if (!validateInput(nama, usiaStr)) return;

        String sql = "UPDATE instruktur_gym SET nama=?, usia=?, keahlian=?, nomor_telepon=? WHERE id_instruktur=?";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, nama);
            stmt.setInt(2, Integer.parseInt(usiaStr));
            stmt.setString(3, keahlian);
            stmt.setString(4, telepon);
            stmt.setInt(5, Integer.parseInt(id));
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate!");
            refreshForm();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteData() {
        if (txtID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel untuk dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM instruktur_gym WHERE id_instruktur=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setInt(1, Integer.parseInt(txtID.getText()));
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                refreshForm(); 
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage(), "Error DB", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        txtID.setText("");
        txtNama.setText("");
        txtUsia.setText("");
        txtKeahlian.setText("");
        txtTelepon.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Test Instruktur");
            f.setSize(800, 600);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.add(new FormInstruktur());
            f.setVisible(true);
        });
    }
}