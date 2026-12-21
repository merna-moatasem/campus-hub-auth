require("dotenv").config();

const express = require("express");
const path = require("path");
const db = require("./db");
const authRouter = require("./auth");
const announcementsRouter = require("./announcements");
const { authenticate } = require("./auth");

const app = express();

app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Home page
app.get("/", (req, res) => {
    res.sendFile(path.join(__dirname, "register.html"));
});

// Login page
app.get("/login", (req, res) => {
    res.sendFile(path.join(__dirname, "login.html"));
});

// Authentication routes
app.use("/auth", authRouter);

// User profile
app.get("/users/me", authenticate, async (req, res) => {
    try {
        const [rows] = await db.query(
            "SELECT id, name, email, role FROM users WHERE id = ?",
            [req.user.id]
        );

        if (rows.length === 0) {
            return res.status(404).json({
                message: "User not found"
            });
        }

        res.json(rows[0]);

    } catch (err) {
        console.error(err);
        res.status(500).json({
            message: "Server error"
        });
    }
});

// Update user profile
app.put("/users/me", authenticate, async (req, res) => {
    const { name, email } = req.body;

    if (!name || name.trim().length < 3) {
        return res.status(400).json({
            message: "Name must be at least 3 characters"
        });
    }

    if (!email || !/^\S+@\S+\.\S+$/.test(email)) {
        return res.status(400).json({
            message: "Invalid email"
        });
    }

    try {
        await db.query(
            "UPDATE users SET name = ?, email = ? WHERE id = ?",
            [name.trim(), email.trim(), req.user.id]
        );

        res.json({
            message: "Profile updated successfully"
        });

    } catch (err) {
        if (err.code === "ER_DUP_ENTRY") {
            return res.status(409).json({
                message: "Email already in use"
            });
        }

        console.error(err);
        res.status(500).json({
            message: "Server error"
        });
    }
});

// Announcements routes
app.use("/announcements", announcementsRouter);

// Server
const PORT = process.env.PORT || 3000;

app.listen(PORT, () => {
    console.log(`Campus Hub server running on port ${PORT}`);
});