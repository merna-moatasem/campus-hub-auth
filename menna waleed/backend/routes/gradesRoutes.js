
const express = require("express");

module.exports = (db, authenticate, authorize) => {
    const router = express.Router();

    // Get grades
    router.get("/", authenticate, async (req, res) => {
        try {
            let query = `
                SELECT g.*, u.full_name AS student_name, c.course_name
                FROM grades g
                JOIN users u ON g.student_id = u.user_id
                JOIN courses c ON g.course_id = c.id
            `;

            let params = [];

            if (req.user.role === "Student") {
                query += " WHERE g.student_id = ?";
                params.push(req.user.id);
            } else if (
                req.user.role !== "Instructor" &&
                req.user.role !== "Admin"
            ) {
                return res.status(403).json({ message: "Access denied" });
            }

            const [grades] = await db.query(query, params);
            res.json(grades);

        } catch (err) {
            console.error(err);
            res.status(500).json({ message: "Server error" });
        }
    });

    // Add grade (Instructor only)
    router.post("/", authenticate, authorize("Instructor"), async (req, res) => {
        try {
            const {
                student_id,
                course_id,
                assessment_name,
                grade,
                max_grade
            } = req.body;

            if (
                !student_id || !course_id || !assessment_name ||
                grade == null || max_grade == null
            ) {
                return res.status(400).json({
                    message: "All fields are required"
                });
            }

            if (
                !Number.isFinite(Number(grade)) ||
                !Number.isFinite(Number(max_grade)) ||
                Number(grade) < 0 ||
                Number(max_grade) <= 0 ||
                Number(grade) > Number(max_grade)
            ) {
                return res.status(400).json({
                    message: "Invalid grade values"
                });
            }

            await db.query(
                `INSERT INTO grades
                (student_id, course_id, assessment_name, grade, max_grade, entered_by)
                VALUES (?, ?, ?, ?, ?, ?)`,
                [
                    student_id,
                    course_id,
                    assessment_name,
                    grade,
                    max_grade,
                    req.user.id
                ]
            );

            res.status(201).json({
                message: "Grade added successfully"
            });

        } catch (err) {
            console.error(err);
            res.status(500).json({ message: "Server error" });
        }
    });

    return router;
};
