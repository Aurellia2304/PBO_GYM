import java.awt.*;
import javax.swing.*;

public class Main extends JFrame {

    public Main() {
        // 1. Setup Jendela Utama
        setTitle("Sistem Manajemen Gym - Dashboard");
        setSize(500, 600); // Ukuran lebih besar agar muat semua tab
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Posisi tengah layar

        // 2. Membuat Komponen Tab
        JTabbedPane tabbedPane = new JTabbedPane();

        // 3. Memasukkan Form (Panel) ke dalam Tab
        tabbedPane.addTab("Data Member", new FormMember());
        tabbedPane.addTab("Data Instruktur", new FormInstruktur());
        tabbedPane.addTab("Jadwal Kelas", new FormJadwal());
        tabbedPane.addTab("Pendaftaran", new FormPendaftaran());
        // 4. Masukkan Tab ke Jendela Utama
        add(tabbedPane, BorderLayout.CENTER);
    }

    @SuppressWarnings("UseSpecificCatch")
    public static void main(String[] args) {
        // Menjalankan aplikasi dengan Thread Swing yang aman
        SwingUtilities.invokeLater(() -> {
            try {
                // Opsional: Menggunakan gaya tampilan sistem (biar tombol terlihat modern)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }
            
            new Main().setVisible(true);
        });
    }
}