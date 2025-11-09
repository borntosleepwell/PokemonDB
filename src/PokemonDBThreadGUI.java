import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Thread untuk menampilkan semua Pokémon dari database
class LoadPokemonThread extends Thread {
    private JTable table;
    private DefaultTableModel model;
    private Connection conn;

    public LoadPokemonThread(JTable table, DefaultTableModel model, Connection conn) {
        this.table = table;
        this.model = model;
        this.conn = conn;
    }

    public void run() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM pokemons");
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_pokemon"),
                    rs.getString("name"),
                    rs.getString("type")
                });
                Thread.sleep(200); // simulasi loading
            }
            System.out.println("✅ Semua Pokémon berhasil dimuat!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat data Pokémon: " + e.getMessage());
        }
    }
}

// Thread untuk menambahkan Pokémon baru ke database
class InsertPokemonThread extends Thread {
    private Connection conn;
    private String name, type;

    public InsertPokemonThread(Connection conn, String name, String type) {
        this.conn = conn;
        this.name = name;
        this.type = type;
    }

    public void run() {
        try {
            String sql = "INSERT INTO pokemons(name, type) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, type);
            ps.executeUpdate();
            System.out.println("⚡ Pokémon baru ditambahkan: " + name + " (" + type + ")");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menambahkan Pokémon: " + e.getMessage());
        }
    }
}

public class PokemonDBThreadGUI extends JFrame {
    private JTextField tfName, tfType;
    private JButton btnAdd, btnLoad;
    private JTable table;
    private DefaultTableModel model;
    private Connection conn;

    public PokemonDBThreadGUI() {
        super("Pokémon Database - JDBC + Thread");

        // Hubungkan ke database
        connectDB();

        // --- Panel Input ---
        tfName = new JTextField(10);
        tfType = new JTextField(10);
        btnAdd = new JButton("Add Pokémon");
        btnLoad = new JButton("Load Pokémon");

        // warna tombol agar lebih "Pokémon" vibes
        btnAdd.setBackground(Color.YELLOW);
        btnLoad.setBackground(Color.CYAN);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(tfName);
        inputPanel.add(new JLabel("Type:"));
        inputPanel.add(tfType);
        inputPanel.add(btnAdd);
        inputPanel.add(btnLoad);

        // --- Tabel Pokémon ---
        model = new DefaultTableModel(new String[]{"ID", "Name", "Type"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // --- Tombol Event ---
        btnAdd.addActionListener(e -> addPokemon());
        btnLoad.addActionListener(e -> loadPokemons());

        // --- Frame Setup ---
        setSize(600, 400); // dibuat sedikit lebih lebar biar tombol kelihatan
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Koneksi ke MySQL
    private void connectDB() {
        String url = "jdbc:mysql://localhost:3306/belajar?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String user = "root";
        String pass = "";
        try {
            conn = DriverManager.getConnection(url, user, pass);
            System.out.println("✅ Terhubung ke MySQL (Pokémon Center)");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Gagal koneksi ke database: " + e.getMessage());
            System.exit(1);
        }
    }

    // Tambahkan Pokémon
    private void addPokemon() {
        String name = tfName.getText().trim();
        String type = tfType.getText().trim();

        if (name.isEmpty() || type.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Harap isi nama dan tipe Pokémon!");
            return;
        }

        InsertPokemonThread insertThread = new InsertPokemonThread(conn, name, type);
        insertThread.start();

        tfName.setText("");
        tfType.setText("");
    }

    // Tampilkan semua Pokémon
    private void loadPokemons() {
        LoadPokemonThread loadThread = new LoadPokemonThread(table, model, conn);
        loadThread.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PokemonDBThreadGUI::new);
    }
}
