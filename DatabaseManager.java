package Lab4;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
	private static final String URL = "jdbc:mysql://localhost:3306/filedb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "12345678";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Додавання
    public void addFile(FileModel file) throws SQLException {
        String sql = "INSERT INTO files (filename, size, type) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, file.getFilename());
            ps.setLong(2, file.getSize());
            ps.setString(3, file.getType());
            ps.executeUpdate();
        }
    }

    // Оновлення
    public void updateFile(FileModel file) throws SQLException {
        String sql = "UPDATE files SET filename=?, size=?, type=? WHERE id=? AND is_deleted=FALSE";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, file.getFilename());
            ps.setLong(2, file.getSize());
            ps.setString(3, file.getType());
            ps.setInt(4, file.getId());
            ps.executeUpdate();
        }
    }

    // М'яке видалення
    public void deleteFile(int id) throws SQLException {
        String sql = "UPDATE files SET is_deleted=TRUE WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Отримати всі (не видалені)
    public List<FileModel> getAllFiles() throws SQLException {
        List<FileModel> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE is_deleted=FALSE ORDER BY uploaded_at DESC";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                files.add(new FileModel(
                    rs.getInt("id"),
                    rs.getString("filename"),
                    rs.getLong("size"),
                    rs.getString("type"),
                    rs.getTimestamp("uploaded_at")
                ));
            }
        }
        return files;
    }

    // Пошук за назвою
    public List<FileModel> searchByName(String name) throws SQLException {
        List<FileModel> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE filename LIKE ? AND is_deleted=FALSE";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    files.add(new FileModel(
                        rs.getInt("id"),
                        rs.getString("filename"),
                        rs.getLong("size"),
                        rs.getString("type"),
                        rs.getTimestamp("uploaded_at")
                    ));
                }
            }
        }
        return files;
    }

}
