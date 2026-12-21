
require("dotenv").config();

const express = require("express");
const cors = require("cors");
const db = require("./db");

const { authenticate } = require("./middleware/auth");

const timetableRoutes = require("./routes/timetable");
const eventsRoutes = require("./routes/events");

const app = express();

app.use(cors());
app.use(express.json());

// Home route
app.get("/", (req, res) => {
    res.json({
        message: "Campus Hub Member 3 Backend is running!"
    });
});

// Test database connection
app.get("/test-db", async (req, res) => {
    try {
        const [rows] = await db.query("SELECT 1 AS result");

        res.json({
            message: "Database connected successfully!",
            data: rows
        });
    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Database connection failed"
        });
    }
});

// Test authentication
app.get("/test-auth", authenticate, (req, res) => {
    res.json({
        message: "Authentication successful!",
        user: req.user
    });
});

// Timetable APIs
app.use("/timetable", timetableRoutes);

// Events APIs
app.use("/events", eventsRoutes);
app.get("/test-events", (req, res) => {
    res.json({
        message: "Events route registration is working!"
    });
});

// Start server
const PORT = process.env.PORT || 3002;

app.listen(PORT, () => {
    console.log(`Member 3 Backend running on port ${PORT}`);
});
