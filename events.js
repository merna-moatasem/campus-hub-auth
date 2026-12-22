const express = require("express");
const db = require("./db");
const { authenticate, authorize } = require("./middleware/auth");

const router = express.Router();

// عرض الأحداث
router.get("/events", async (req, res) => {
    try {
        const [events] = await db.query(
            `SELECT id, title, description, location,
                    DATE_FORMAT(event_date, '%Y-%m-%d %H:%i') AS event_date
             FROM events ORDER BY event_date`
        );
        res.json({ events });
    } catch (err) {
        console.error(err);
        res.status(500).json({ message: "Failed to get events" });
    }
});

// إضافة حدث (دكتور أو أدمن)
router.post("/events", authenticate, authorize("Instructor", "Admin"), async (req, res) => {
    try {
        const { title, description, event_date, location } = req.body;

        if (!title?.trim() || !/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}(:\d{2})?$/.test(event_date || "")) {
            return res.status(400).json({ message: "Title and date (YYYY-MM-DD HH:MM) are required" });
        }

        const [result] = await db.query(
            `INSERT INTO events (created_by, title, description, event_date, location)
             VALUES (?, ?, ?, ?, ?)`,
            [req.user.id, title.trim(), description || null, event_date, location || null]
        );
        res.status(201).json({ message: "Event created", id: result.insertId });
    } catch (err) {
        console.error(err);
        res.status(500).json({ message: "Failed to create event" });
    }
});

// تسجيل الحضور
router.post("/events/:id/rsvp", authenticate, async (req, res) => {
    try {
        const { status } = req.body;

        if (!["Going", "Not Going"].includes(status)) {
            return res.status(400).json({ message: "Invalid status" });
        }

        await db.query(
            `INSERT INTO event_rsvps (event_id, user_id, status) VALUES (?, ?, ?)
             ON DUPLICATE KEY UPDATE status = ?`,
            [req.params.id, req.user.id, status, status]
        );
        res.json({ message: "Response saved" });
    } catch (err) {
        console.error(err);
        res.status(500).json({ message: "Failed to save response" });
    }
});

// جدول المستخدم الحالي
router.get("/timetable", authenticate, async (req, res) => {
    try {
        const [timetable] = await db.query(
            `SELECT t.id, c.course_name, c.course_code,
                    COALESCE(c.instructor, '') AS instructor,
                    t.day_of_week, t.room,
                    TIME_FORMAT(t.start_time, '%H:%i') AS start_time,
                    TIME_FORMAT(t.end_time, '%H:%i') AS end_time
             FROM timetable_slots t
             JOIN courses c ON c.id = t.course_id
             WHERE t.user_id = ?
             ORDER BY FIELD(t.day_of_week, 'Saturday', 'Sunday', 'Monday',
                            'Tuesday', 'Wednesday', 'Thursday', 'Friday'), t.start_time`,
            [req.user.id]
        );
        res.json({ timetable });
    } catch (err) {
        console.error(err);
        res.status(500).json({ message: "Failed to get timetable" });
    }
});

module.exports = router;
