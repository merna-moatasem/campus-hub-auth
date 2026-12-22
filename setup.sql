CREATE DATABASE IF NOT EXISTS campus_hub;




USE campus_hub;

CREATE TABLE IF NOT EXISTS roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE
);

INSERT IGNORE INTO roles (role_name)
VALUES
('Student'),
('Instructor'),
('Admin');

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (role_id)
    REFERENCES roles(role_id)
);

CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    instructor VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS materials (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (course_id)
    REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS timetable_slots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    course_id INT NOT NULL,
    day_of_week VARCHAR(15) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
    REFERENCES users(user_id),

    FOREIGN KEY (course_id)
    REFERENCES courses(id),

    CHECK (end_time > start_time)
);

CREATE TABLE IF NOT EXISTS events (
    id INT AUTO_INCREMENT PRIMARY KEY,
    created_by INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    event_date DATETIME NOT NULL,
    location VARCHAR(150),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (created_by)
    REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS event_rsvps (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_id INT NOT NULL,
    user_id INT NOT NULL,
    status ENUM('Going', 'Not Going') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE (event_id, user_id),

    FOREIGN KEY (event_id)
    REFERENCES events(id),

    FOREIGN KEY (user_id)
    REFERENCES users(user_id)
);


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

-- Demo data
INSERT IGNORE INTO courses (course_name, course_code, instructor) VALUES ('Android Development', 'CH101', 'Dr. Demo');
INSERT INTO materials (course_id, title, file_name, file_type) SELECT id, 'Android Development Intro', 'Android_Development_Intro.pdf', 'PDF' FROM courses WHERE course_code='CH101' AND NOT EXISTS (SELECT 1 FROM materials WHERE file_name='Android_Development_Intro.pdf');
INSERT IGNORE INTO courses (course_name, course_code, instructor) VALUES ('Artificial Intelligence', 'CH102', 'Dr. Demo');
INSERT INTO materials (course_id, title, file_name, file_type) SELECT id, 'Artificial Intelligence Intro', 'Artificial_Intelligence_Intro.pdf', 'PDF' FROM courses WHERE course_code='CH102' AND NOT EXISTS (SELECT 1 FROM materials WHERE file_name='Artificial_Intelligence_Intro.pdf');
INSERT IGNORE INTO courses (course_name, course_code, instructor) VALUES ('Mobile Application Development', 'CH103', 'Dr. Demo');
INSERT INTO materials (course_id, title, file_name, file_type) SELECT id, 'Mobile Application Development Intro', 'Mobile_Application_Development_Intro.pdf', 'PDF' FROM courses WHERE course_code='CH103' AND NOT EXISTS (SELECT 1 FROM materials WHERE file_name='Mobile_Application_Development_Intro.pdf');
INSERT IGNORE INTO courses (course_name, course_code, instructor) VALUES ('Software Engineering', 'CH104', 'Dr. Demo');
INSERT INTO materials (course_id, title, file_name, file_type) SELECT id, 'Software Engineering Intro', 'Software_Engineering_Intro.pdf', 'PDF' FROM courses WHERE course_code='CH104' AND NOT EXISTS (SELECT 1 FROM materials WHERE file_name='Software_Engineering_Intro.pdf');
INSERT INTO announcements (title, content, created_by)
SELECT 'Welcome to Campus Hub', 'This is a demo announcement.', u.user_id FROM users u JOIN roles r ON u.role_id=r.role_id
WHERE r.role_name IN ('Instructor','Admin') AND NOT EXISTS (SELECT 1 FROM announcements) LIMIT 1;
