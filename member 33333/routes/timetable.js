
const express = require("express");
const router = express.Router();

const db = require("../db");
const { authenticate } = require("../middleware/auth");

// GET student's timetable
router.get("/", authenticate, async (req, res) => {
    try {
        const userId = req.user.id;

        const [rows] = await db.query(
            `SELECT
                timetable_slots.id,
                timetable_slots.day_of_week,
                timetable_slots.start_time,
                timetable_slots.end_time,
                timetable_slots.room,
                courses.course_name,
                courses.course_code,
                courses.instructor
            FROM timetable_slots
            JOIN courses
                ON timetable_slots.course_id = courses.id
            WHERE timetable_slots.user_id = ?
            ORDER BY
                FIELD(
                    timetable_slots.day_of_week,
                    'Saturday',
                    'Sunday',
                    'Monday',
                    'Tuesday',
                    'Wednesday',
                    'Thursday',
                    'Friday'
                ),
                timetable_slots.start_time`,
            [userId]
        );

        res.status(200).json({
            message: "Timetable retrieved successfully",
            timetable: rows
        });

    } catch (error) {
        console.error("Timetable Error:", error);

        res.status(500).json({
            message: "Failed to retrieve timetable"
        });
    }
});

module.exports = router;
