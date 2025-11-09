package Lab4;

import java.sql.Timestamp;

public class FileModel {

    private int id;
    private String filename;
    private long size;
    private String type;
    private Timestamp uploadedAt;

    // Конструктор для додавання (без id і дати)
    public FileModel(String filename, long size, String type) {
        this.filename = filename;
        this.size = size;
        this.type = type;
    }

    // Конструктор для читання з БД
    public FileModel(int id, String filename, long size, String type, Timestamp uploadedAt) {
        this.id = id;
        this.filename = filename;
        this.size = size;
        this.type = type;
        this.uploadedAt = uploadedAt;
    }

    // === Getters ===
    public int getId() { return id; }
    public String getFilename() { return filename; }
    public long getSize() { return size; }
    public String getType() { return type; }
    public Timestamp getUploadedAt() { return uploadedAt; }

    // === Setters ===
    public void setId(int id) { this.id = id; }
    public void setFilename(String filename) { this.filename = filename; }
    public void setSize(long size) { this.size = size; }
    public void setType(String type) { this.type = type; }
    public void setUploadedAt(Timestamp uploadedAt) { this.uploadedAt = uploadedAt; }

    @Override
    public String toString() {
        return String.format("%s (%d Б, %s)", filename, size, type);
    }
}