
const express = require("express");
const router = express.Router();
console.log("Events router loaded successfully!");

const db = require("../db");
const { authenticate, authorize } = require("../middleware/auth");

// GET all events
router.get("/", async (req, res) => {
    try {
        const [events] = await db.query(`
            SELECT
                events.id,
                events.title,
                events.description,
                events.event_date,
                events.location,
                events.created_at,
                users.full_name AS created_by_name
            FROM events
            JOIN users ON events.created_by = users.user_id
            ORDER BY events.event_date ASC
        `);

        res.status(200).json({
            message: "Events retrieved successfully",
            events
        });

    } catch (error) {
        console.error("Get Events Error:", error);

        res.status(500).json({
            message: "Failed to retrieve events"
        });
    }
});

// GET event details
router.get("/:id", async (req, res) => {
    try {
        const eventId = req.params.id;

        const [events] = await db.query(
            `SELECT
                events.id,
                events.title,
                events.description,
                events.event_date,
                events.location,
                events.created_at,
                users.full_name AS created_by_name
            FROM events
            JOIN users ON events.created_by = users.user_id
            WHERE events.id = ?`,
            [eventId]
        );

        if (events.length === 0) {
            return res.status(404).json({
                message: "Event not found"
            });
        }

        res.status(200).json({
            message: "Event details retrieved successfully",
            event: events[0]
        });

    } catch (error) {
        console.error("Get Event Error:", error);

        res.status(500).json({
            message: "Failed to retrieve event"
        });
    }
});

// CREATE event
router.post("/", authenticate, async (req, res) => {
    try {
        const { title, description, event_date, location } = req.body;
        const createdBy = req.user.id;

        if (!title || !event_date) {
            return res.status(400).json({
                message: "Title and event date are required"
            });
        }

        const [result] = await db.query(
            `INSERT INTO events
            (created_by, title, description, event_date, location)
            VALUES (?, ?, ?, ?, ?)`,
            [createdBy, title, description || null, event_date, location || null]
        );

        res.status(201).json({
            message: "Event created successfully",
            eventId: result.insertId
        });

    } catch (error) {
        console.error("Create Event Error:", error);

        res.status(500).json({
            message: "Failed to create event"
        });
    }
});

// UPDATE event
router.put("/:id", authenticate, async (req, res) => {
    try {
        const eventId = req.params.id;
        const { title, description, event_date, location } = req.body;
        const userId = req.user.id;

        const [events] = await db.query(
            "SELECT created_by FROM events WHERE id = ?",
            [eventId]
        );

        if (events.length === 0) {
            return res.status(404).json({
                message: "Event not found"
            });
        }

        if (
            events[0].created_by !== userId &&
            req.user.role !== "Admin"
        ) {
            return res.status(403).json({
                message: "You are not allowed to update this event"
            });
        }

        const [result] = await db.query(
            `UPDATE events
            SET title = ?, description = ?, event_date = ?, location = ?
            WHERE id = ?`,
            [
                title,
                description || null,
                event_date,
                location || null,
                eventId
            ]
        );

        res.status(200).json({
            message: "Event updated successfully"
        });

    } catch (error) {
        console.error("Update Event Error:", error);

        res.status(500).json({
            message: "Failed to update event"
        });
    }
});

// DELETE event
router.delete("/:id", authenticate, async (req, res) => {
    try {
        const eventId = req.params.id;
        const userId = req.user.id;

        const [events] = await db.query(
            "SELECT created_by FROM events WHERE id = ?",
            [eventId]
        );

        if (events.length === 0) {
            return res.status(404).json({
                message: "Event not found"
            });
        }

        if (
            events[0].created_by !== userId &&
            req.user.role !== "Admin"
        ) {
            return res.status(403).json({
                message: "You are not allowed to delete this event"
            });
        }

        await db.query(
            "DELETE FROM event_rsvps WHERE event_id = ?",
            [eventId]
        );

        await db.query(
            "DELETE FROM events WHERE id = ?",
            [eventId]
        );

        res.status(200).json({
            message: "Event deleted successfully"
        });

    } catch (error) {
        console.error("Delete Event Error:", error);

        res.status(500).json({
            message: "Failed to delete event"
        });
    }
});

// RSVP to event (Going / Not Going)
router.post("/:id/rsvp", authenticate, async (req, res) => {
    try {
        const eventId = req.params.id;
        const userId = req.user.id;
        const { status } = req.body;

        if (!["Going", "Not Going"].includes(status)) {
            return res.status(400).json({
                message: "Status must be Going or Not Going"
            });
        }

        const [events] = await db.query(
            "SELECT id FROM events WHERE id = ?",
            [eventId]
        );

        if (events.length === 0) {
            return res.status(404).json({
                message: "Event not found"
            });
        }

        await db.query(
            `INSERT INTO event_rsvps (event_id, user_id, status)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE status = VALUES(status)`,
            [eventId, userId, status]
        );

        res.status(200).json({
            message: "RSVP saved successfully",
            status
        });

    } catch (error) {
        console.error("RSVP Error:", error);

        res.status(500).json({
            message: "Failed to save RSVP"
        });
    }
});

module.exports = router;
