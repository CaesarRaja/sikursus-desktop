package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.User;
import util.UserSession;

public class ProfilSayaFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();
    private User currentUser;
    private String selectedPhotoPath;

    // Komponen Profil
    private JLabel lblFotoPreview;
    private JButton btnPilihFoto;
    private JTextField txtUsername;
    private JComboBox<String> cmbRole;
    private JTextField txtStatus;
    private JTextField txtNamaLengkap;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JButton btnSimpanProfil;

    // Komponen Ganti Password
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JCheckBox chkTampilkanPassword;
    private char defaultEchoChar;
    private JButton btnGantiPassword;
    private JButton btnTutup;

    public ProfilSayaFrame() {
        initUI();
        loadProfilFromSession();
    }

    private void initUI() {
        setTitle("Profil Saya - SIKURSUS Desktop");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel("Profil Pengguna & Keamanan Akun");
        lblHeader.setFont(new Font("Tahoma", Font.BOLD, 16));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.weighty = 1.0;

        // --- PANEL KIRI: DATA PROFIL ---
        JPanel panelProfil = new JPanel(new GridBagLayout());
        panelProfil.setBorder(BorderFactory.createTitledBorder("Informasi & Edit Profil"));
        GridBagConstraints gp = new GridBagConstraints();
        gp.insets = new Insets(5, 8, 5, 8);
        gp.fill = GridBagConstraints.HORIZONTAL;

        lblFotoPreview = new JLabel("Belum Ada Foto", SwingConstants.CENTER);
        lblFotoPreview.setPreferredSize(new Dimension(110, 110));
        lblFotoPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        lblFotoPreview.setOpaque(true);
        lblFotoPreview.setBackground(new Color(245, 245, 245));

        btnPilihFoto = new JButton("Pilih Foto...");
        btnPilihFoto.addActionListener(e -> pilihFotoProfil());

        JPanel panelFoto = new JPanel(new BorderLayout(5, 5));
        panelFoto.add(lblFotoPreview, BorderLayout.CENTER);
        panelFoto.add(btnPilihFoto, BorderLayout.SOUTH);

        gp.gridx = 0;
        gp.gridy = 0;
        gp.gridheight = 6;
        gp.anchor = GridBagConstraints.NORTH;
        panelProfil.add(panelFoto, gp);

        gp.gridheight = 1;
        gp.anchor = GridBagConstraints.WEST;

        txtUsername = new JTextField(18);
        cmbRole = new JComboBox<>(new String[]{"ADMIN", "OPERATOR"});
        txtStatus = createReadOnlyField();
        txtNamaLengkap = new JTextField(18);
        txtEmail = new JTextField(18);
        txtNoHp = new JTextField(18);

        addFormRow(panelProfil, gp, 1, 0, "Username:", txtUsername);
        addFormRow(panelProfil, gp, 1, 1, "Role:", cmbRole);
        addFormRow(panelProfil, gp, 1, 2, "Status Akun:", txtStatus);
        addFormRow(panelProfil, gp, 1, 3, "Nama Lengkap:", txtNamaLengkap);
        addFormRow(panelProfil, gp, 1, 4, "Email:", txtEmail);
        addFormRow(panelProfil, gp, 1, 5, "Nomor HP:", txtNoHp);

        btnSimpanProfil = new JButton("Simpan Perubahan");
        btnSimpanProfil.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnSimpanProfil.addActionListener(e -> simpanPerubahanProfil());

        gp.gridx = 1;
        gp.gridy = 6;
        gp.gridwidth = 2;
        gp.anchor = GridBagConstraints.EAST;
        panelProfil.add(btnSimpanProfil, gp);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        centerPanel.add(panelProfil, gbc);

        // --- PANEL KANAN: GANTI PASSWORD ---
        JPanel panelPassword = new JPanel(new GridBagLayout());
        panelPassword.setBorder(BorderFactory.createTitledBorder("Ganti Password"));
        GridBagConstraints gpw = new GridBagConstraints();
        gpw.insets = new Insets(5, 8, 5, 8);
        gpw.fill = GridBagConstraints.HORIZONTAL;
        gpw.anchor = GridBagConstraints.NORTHWEST;

        txtPasswordLama = new JPasswordField(15);
        txtPasswordBaru = new JPasswordField(15);
        txtKonfirmasiPassword = new JPasswordField(15);
        defaultEchoChar = txtPasswordLama.getEchoChar();

        chkTampilkanPassword = new JCheckBox("Tampilkan Password");
        chkTampilkanPassword.addActionListener(e -> toggleTampilkanPassword());

        gpw.gridx = 0; gpw.gridy = 0;
        panelPassword.add(new JLabel("Password Lama:"), gpw);
        gpw.gridy = 1;
        panelPassword.add(txtPasswordLama, gpw);

        gpw.gridy = 2;
        panelPassword.add(new JLabel("Password Baru:"), gpw);
        gpw.gridy = 3;
        panelPassword.add(txtPasswordBaru, gpw);

        gpw.gridy = 4;
        panelPassword.add(new JLabel("Konfirmasi Password Baru:"), gpw);
        gpw.gridy = 5;
        panelPassword.add(txtKonfirmasiPassword, gpw);

        gpw.gridy = 6;
        panelPassword.add(chkTampilkanPassword, gpw);

        btnGantiPassword = new JButton("Ubah Password");
        btnGantiPassword.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnGantiPassword.addActionListener(e -> prosesGantiPassword());

        gpw.gridy = 7;
        gpw.insets = new Insets(10, 8, 6, 8);
        panelPassword.add(btnGantiPassword, gpw);

        gpw.gridy = 8;
        gpw.weighty = 1.0;
        panelPassword.add(new JPanel(), gpw);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.4;
        centerPanel.add(panelPassword, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        footerPanel.add(btnTutup);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void toggleTampilkanPassword() {
        char echo = chkTampilkanPassword.isSelected() ? (char) 0 : defaultEchoChar;
        txtPasswordLama.setEchoChar(echo);
        txtPasswordBaru.setEchoChar(echo);
        txtKonfirmasiPassword.setEchoChar(echo);
    }

    private JTextField createReadOnlyField() {
        JTextField tf = new JTextField(18);
        tf.setEditable(false);
        tf.setBackground(new Color(235, 235, 235));
        return tf;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int startCol, int row, String label, Component field) {
        gbc.gridwidth = 1;
        gbc.gridx = startCol;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = startCol + 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void loadProfilFromSession() {
        User sessionUser = UserSession.getCurrentUser();
        if (sessionUser == null) {
            JOptionPane.showMessageDialog(this, "Session tidak valid. Silakan login ulang.");
            dispose();
            return;
        }

        try {
            User freshUser = userDAO.findById(sessionUser.getIdUser());
            this.currentUser = (freshUser != null) ? freshUser : sessionUser;
            UserSession.setCurrentUser(this.currentUser);
        } catch (SQLException ex) {
            this.currentUser = sessionUser;
            JOptionPane.showMessageDialog(this, "Gagal memuat data terbaru: " + ex.getMessage());
        }

        txtUsername.setText(currentUser.getUsername());
        cmbRole.setSelectedItem(currentUser.getRole().toUpperCase());
        txtStatus.setText(currentUser.isAktif() ? "AKTIF" : "NONAKTIF");
        txtNamaLengkap.setText(currentUser.getNamaLengkap() != null ? currentUser.getNamaLengkap() : "");
        txtEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        txtNoHp.setText(currentUser.getNoHp() != null ? currentUser.getNoHp() : "");

        selectedPhotoPath = currentUser.getFotoProfil();
        tampilkanFotoPreview(selectedPhotoPath);
    }

    private void pilihFotoProfil() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileAsli = chooser.getSelectedFile();
            try {
                Path folderTujuan = Paths.get("uploads", "profiles");
                Files.createDirectories(folderTujuan);

                String ekstensi = getFileExtension(fileAsli.getName());
                String namaFileBaru = "user_" + currentUser.getIdUser() + "_" + System.currentTimeMillis() + ekstensi;
                Path targetPath = folderTujuan.resolve(namaFileBaru);

                Files.copy(fileAsli.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                selectedPhotoPath = targetPath.toString().replace("\\", "/");
                tampilkanFotoPreview(selectedPhotoPath);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal memproses file foto: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tampilkanFotoPreview(String path) {
        if (path == null || path.trim().isEmpty()) {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("Belum Ada Foto");
            return;
        }
        File imgFile = new File(path);
        if (imgFile.exists()) {
            ImageIcon rawIcon = new ImageIcon(imgFile.getAbsolutePath());
            Image scaled = rawIcon.getImage().getScaledInstance(110, 110, Image.SCALE_SMOOTH);
            lblFotoPreview.setText("");
            lblFotoPreview.setIcon(new ImageIcon(scaled));
        } else {
            lblFotoPreview.setIcon(null);
            lblFotoPreview.setText("File Hilang");
        }
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return (lastDot > 0) ? fileName.substring(lastDot) : ".png";
    }

    private void simpanPerubahanProfil() {
        String username = txtUsername.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        String nama = txtNamaLengkap.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama lengkap tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            txtNamaLengkap.requestFocus();
            return;
        }

        try {
            if (userDAO.isUsernameTaken(username, currentUser.getIdUser())) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan oleh akun lain!", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocus();
                return;
            }

            currentUser.setUsername(username);
            currentUser.setRole(role);
            currentUser.setNamaLengkap(nama);
            currentUser.setEmail(email);
            currentUser.setNoHp(noHp);
            currentUser.setFotoProfil(selectedPhotoPath);

            if (userDAO.updateProfile(currentUser)) {
                UserSession.setCurrentUser(currentUser);
                JOptionPane.showMessageDialog(this, "Perubahan profil berhasil disimpan!");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui data profil.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesGantiPassword() {
        char[] passLama = txtPasswordLama.getPassword();
        char[] passBaru = txtPasswordBaru.getPassword();
        char[] konfirmasi = txtKonfirmasiPassword.getPassword();

        try {
            if (passLama.length == 0) {
                JOptionPane.showMessageDialog(this, "Password lama wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordLama.requestFocus();
                return;
            }

            if (passBaru.length == 0) {
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }

            if (!Arrays.equals(passBaru, konfirmasi)) {
                JOptionPane.showMessageDialog(this, "Konfirmasi password baru tidak sama!", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtKonfirmasiPassword.requestFocus();
                return;
            }

            if (Arrays.equals(passLama, passBaru)) {
                JOptionPane.showMessageDialog(this, "Password baru tidak boleh sama dengan password lama!", "Validasi", JOptionPane.WARNING_MESSAGE);
                txtPasswordBaru.requestFocus();
                return;
            }

            boolean berhasil = userDAO.changePassword(currentUser.getIdUser(), passLama, passBaru);
            if (berhasil) {
                JOptionPane.showMessageDialog(this, "Password berhasil diubah! Silakan gunakan password baru saat login berikutnya.");
                txtPasswordLama.setText("");
                txtPasswordBaru.setText("");
                txtKonfirmasiPassword.setText("");
                chkTampilkanPassword.setSelected(false);
                toggleTampilkanPassword();
            } else {
                JOptionPane.showMessageDialog(this, "Password lama salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
                txtPasswordLama.requestFocus();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Kesalahan database: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(passLama, '\0');
            Arrays.fill(passBaru, '\0');
            Arrays.fill(konfirmasi, '\0');
        }
    }
}