USE campus_hub;

CREATE TABLE IF NOT EXISTS grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    assessment_name VARCHAR(100) NOT NULL,
    grade DECIMAL(5,2) NOT NULL,
    max_grade DECIMAL(5,2) NOT NULL,
    entered_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (student_id, course_id, assessment_name),
    FOREIGN KEY (student_id) REFERENCES users(user_id),
    FOREIGN KEY (course_id) REFERENCES courses(id),
    FOREIGN KEY (entered_by) REFERENCES users(user_id)
);

INSERT IGNORE INTO roles (role_name) VALUES ('Admin');

-- حساب أدمن للتجربة، بنفس باسورد حساب الدكتور
INSERT IGNORE INTO users (full_name, email, password, role_id)
SELECT 'Admin', 'admin@campus.com', u.password,
       (SELECT role_id FROM roles WHERE role_name = 'Admin')
FROM users u JOIN roles r ON u.role_id = r.role_id
WHERE r.role_name = 'Instructor'
ORDER BY u.user_id LIMIT 1;

-- درجة تجربة لكل طالب
INSERT IGNORE INTO grades (student_id, course_id, assessment_name, grade, max_grade, entered_by)
SELECT s.user_id, c.id, 'Midterm', 18, 20, i.id
FROM users s
JOIN roles r ON s.role_id = r.role_id AND r.role_name = 'Student'
JOIN (SELECT MIN(id) AS id FROM courses) c
JOIN (SELECT MIN(u.user_id) AS id FROM users u JOIN roles x ON u.role_id = x.role_id
      WHERE x.role_name = 'Instructor') i
WHERE i.id IS NOT NULL;

SELECT u.email, r.role_name FROM users u JOIN roles r ON u.role_id = r.role_id;
