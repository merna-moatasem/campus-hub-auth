
const express = require("express");

module.exports = (db, authenticate, authorize) => {
    const router = express.Router();

    // Get all users (Admin only)
    router.get(
        "/users",
        authenticate,
        authorize("Admin"),
        async (req, res) => {
            try {
                const [users] = await db.query(`
                    SELECT u.user_id, u.full_name, u.email,
                           r.role_name, u.created_at
                    FROM users u
                    JOIN roles r ON u.role_id = r.role_id
                `);

                res.json(users);
            } catch (err) {
                console.error(err);
                res.status(500).json({ message: "Server error" });
            }
        }
    );

    // Get all courses (Admin only)
    router.get(
        "/courses",
        authenticate,
        authorize("Admin"),
        async (req, res) => {
            try {
                const [courses] = await db.query(
                    "SELECT * FROM courses"
                );

                res.json(courses);
            } catch (err) {
                console.error(err);
                res.status(500).json({ message: "Server error" });
            }
        }
    );
    // Get Admin Statistics
    router.get(
        "/statistics",
        authenticate,
        authorize("Admin"),
        async (req, res) => {
            try {
                const [stats] = await db.query(`
                    SELECT
                        (SELECT COUNT(*) FROM users) AS total_users,
                        (SELECT COUNT(*) FROM users u
                         JOIN roles r ON u.role_id = r.role_id
                         WHERE r.role_name = 'Student') AS total_students,
                        (SELECT COUNT(*) FROM users u
                         JOIN roles r ON u.role_id = r.role_id
                         WHERE r.role_name = 'Instructor') AS total_instructors,
                        (SELECT COUNT(*) FROM courses) AS total_courses,
                        (SELECT COUNT(*) FROM materials) AS total_materials,
                        (SELECT COUNT(*) FROM grades) AS total_grades
                `);

                res.json(stats[0]);
            } catch (err) {
                console.error(err);
                res.status(500).json({ message: "Server error" });
            }
        }
    );

    return router;
};
