cCREATE DATABASE IF NOT EXISTS filedb CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE filedb;

CREATE TABLE IF NOT EXISTS files (
    id INT PRIMARY KEY AUTO_INCREMENT,
    filename VARCHAR(100) NOT NULL,
    size BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    uploaded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

INSERT INTO files (filename, size, type) VALUES
('document.pdf', 204800, 'pdf'),
('photo.jpg', 512000, 'jpg'),
('video.mp4', 10485760, 'mp4');