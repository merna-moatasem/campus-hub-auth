CREATE DATABASE IF NOT EXISTS campus_hub;
USE campus_hub;

CREATE TABLE IF NOT EXISTS announcements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    course_id INT NULL,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS announcement_reads (
    id INT AUTO_INCREMENT PRIMARY KEY,
    announcement_id INT NOT NULL,
    user_id INT NOT NULL,
    is_read TINYINT(1) DEFAULT 1,
    read_at TIMESTAMP NULL,
    UNIQUE KEY unique_announcement_user (announcement_id, user_id),
    FOREIGN KEY (announcement_id)
        REFERENCES announcements(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE CASCADE
);
