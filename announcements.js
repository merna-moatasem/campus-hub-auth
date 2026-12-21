const express = require("express");
const router = express.Router();
const db = require("./db");
const { authenticate } = require("./auth");

// CHECK PERMISSIONS
function canManageAnnouncements(role) {
    return ["Instructor", "Admin"].includes(role);
}

// GET ALL ANNOUNCEMENTS
router.get("/", async (req, res) => {
    try {
        let sql = `
            SELECT
                announcements.*,
                courses.course_name,
                users.full_name AS created_by_name
            FROM announcements
            LEFT JOIN courses
                ON announcements.course_id = courses.id
            JOIN users
                ON announcements.created_by = users.user_id
        `;

        const params = [];

        if (req.query.courseId) {
            sql += " WHERE announcements.course_id = ?";
            params.push(req.query.courseId);
        }

        sql += " ORDER BY announcements.created_at DESC";

        const [rows] = await db.query(sql, params);

        res.json(rows);

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Database error"
        });
    }
});

// CREATE ANNOUNCEMENT
router.post("/", authenticate, async (req, res) => {
    try {
        if (!canManageAnnouncements(req.user.role)) {
            return res.status(403).json({
                message: "Only Admins and Instructors can create announcements"
            });
        }

        const { title, content, course_id } = req.body;

        if (!title || !content) {
            return res.status(400).json({
                message: "Title and content are required"
            });
        }

        const [result] = await db.query(
            `INSERT INTO announcements
            (title, content, course_id, created_by)
            VALUES (?, ?, ?, ?)`,
            [
                title.trim(),
                content.trim(),
                course_id || null,
                req.user.id
            ]
        );

        res.status(201).json({
            message: "Announcement created successfully",
            announcementId: result.insertId
        });

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Failed to create announcement"
        });
    }
});

// UPDATE ANNOUNCEMENT
router.put("/:id", authenticate, async (req, res) => {
    try {
        if (!canManageAnnouncements(req.user.role)) {
            return res.status(403).json({
                message: "Only Admins and Instructors can update announcements"
            });
        }

        const { title, content, course_id } = req.body;

        if (!title || !content) {
            return res.status(400).json({
                message: "Title and content are required"
            });
        }

        const [result] = await db.query(
            `UPDATE announcements
            SET title = ?, content = ?, course_id = ?
            WHERE id = ?`,
            [
                title.trim(),
                content.trim(),
                course_id || null,
                req.params.id
            ]
        );

        if (result.affectedRows === 0) {
            return res.status(404).json({
                message: "Announcement not found"
            });
        }

        res.json({
            message: "Announcement updated successfully"
        });

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Failed to update announcement"
        });
    }
});

// DELETE ANNOUNCEMENT
router.delete("/:id", authenticate, async (req, res) => {
    try {
        if (!canManageAnnouncements(req.user.role)) {
            return res.status(403).json({
                message: "Only Admins and Instructors can delete announcements"
            });
        }

        const [result] = await db.query(
            "DELETE FROM announcements WHERE id = ?",
            [req.params.id]
        );

        if (result.affectedRows === 0) {
            return res.status(404).json({
                message: "Announcement not found"
            });
        }

        res.json({
            message: "Announcement deleted successfully"
        });

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Failed to delete announcement"
        });
    }
});

// MARK ANNOUNCEMENT AS READ
router.post("/:id/read", authenticate, async (req, res) => {
    try {
        const announcementId = req.params.id;
        const userId = req.user.id;

        const [announcements] = await db.query(
            "SELECT id FROM announcements WHERE id = ?",
            [announcementId]
        );

        if (announcements.length === 0) {
            return res.status(404).json({
                message: "Announcement not found"
            });
        }

        await db.query(
            `INSERT INTO announcement_reads
            (announcement_id, user_id, is_read, read_at)
            VALUES (?, ?, TRUE, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE
            is_read = TRUE,
            read_at = CURRENT_TIMESTAMP`,
            [announcementId, userId]
        );

        res.json({
            message: "Announcement marked as read"
        });

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Failed to mark announcement as read"
        });
    }
});

// GET ANNOUNCEMENT READ STATUS
router.get("/:id/read", authenticate, async (req, res) => {
    try {
        const [rows] = await db.query(
            `SELECT
                announcements.id,
                announcements.title,
                CASE
                    WHEN announcement_reads.is_read = TRUE THEN TRUE
                    ELSE FALSE
                END AS is_read,
                announcement_reads.read_at
            FROM announcements
            LEFT JOIN announcement_reads
                ON announcements.id = announcement_reads.announcement_id
                AND announcement_reads.user_id = ?
            WHERE announcements.id = ?`,
            [req.user.id, req.params.id]
        );

        if (rows.length === 0) {
            return res.status(404).json({
                message: "Announcement not found"
            });
        }

        res.json(rows[0]);

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Failed to get read status"
        });
    }
});

module.exports = router;
