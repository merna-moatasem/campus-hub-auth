require("dotenv").config();

const express = require("express");
const path = require("path");
const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const db = require("./db");

const app = express();

app.use(express.json());

// Check required environment variables
if (!process.env.JWT_SECRET) {
    throw new Error("JWT_SECRET is missing from .env");
}

// Authentication middleware
function authenticate(req, res, next) {
    const header = req.headers.authorization || "";
    const token = header.startsWith("Bearer ")
        ? header.slice(7)
        : null;

    if (!token) {
        return res.status(401).json({ message: "No token provided" });
    }

    try {
        req.user = jwt.verify(token, process.env.JWT_SECRET);
        next();
    } catch (err) {
        return res.status(401).json({
            message: "Invalid or expired token"
        });
    }
}

// Authorization middleware
function authorize(...allowedRoles) {
    return (req, res, next) => {
        if (!req.user || !allowedRoles.includes(req.user.role)) {
            return res.status(403).json({ message: "Access denied" });
        }

        next();
    };
}

// Home page
app.get("/", (req, res) => {
    res.sendFile(path.join(__dirname, "register.html"));
});

// Login page
app.get("/login", (req, res) => {
    res.sendFile(path.join(__dirname, "login.html"));
});

// Register
app.post("/auth/register", async (req, res) => {
    try {
        const { full_name, email, password, role } = req.body;

        if (!full_name || !email || !password) {
            return res.status(400).json({
                message: "All fields are required"
            });
        }

        if (password.length < 6) {
            return res.status(400).json({
                message: "Password must be at least 6 characters"
            });
        }

        if (role && !["Student", "Instructor"].includes(role)) {
            return res.status(400).json({
                message: "Invalid role"
            });
        }

        const roleName = role || "Student";

        const [roles] = await db.query(
            "SELECT role_id FROM roles WHERE role_name = ?",
            [roleName]
        );

        if (roles.length === 0) {
            return res.status(400).json({
                message: "Role not found"
            });
        }

        const hashedPassword = await bcrypt.hash(password, 10);

        await db.query(
            `INSERT INTO users
            (full_name, email, password, role_id)
            VALUES (?, ?, ?, ?)`,
            [
                full_name.trim(),
                email.trim().toLowerCase(),
                hashedPassword,
                roles[0].role_id
            ]
        );

        res.status(201).json({
            message: "Account created successfully"
        });

    } catch (err) {
        if (err.code === "ER_DUP_ENTRY") {
            return res.status(409).json({
                message: "Email already registered"
            });
        }

        console.error(err);

        res.status(500).json({
            message: "Server error"
        });
    }
});

// Login
app.post("/auth/login", async (req, res) => {
    try {
        const { email, password } = req.body;

        if (!email || !password) {
            return res.status(400).json({
                message: "Email and password are required"
            });
        }

        const [rows] = await db.query(
            `SELECT u.user_id, u.full_name, u.email,
                    u.password, r.role_name
             FROM users u
             JOIN roles r ON u.role_id = r.role_id
             WHERE u.email = ?`,
            [email.trim().toLowerCase()]
        );

        if (rows.length === 0) {
            return res.status(401).json({
                message: "Invalid email or password"
            });
        }

        const user = rows[0];

        const match = await bcrypt.compare(
            password,
            user.password
        );

        if (!match) {
            return res.status(401).json({
                message: "Invalid email or password"
            });
        }

        const token = jwt.sign(
            {
                id: user.user_id,
                role: user.role_name
            },
            process.env.JWT_SECRET,
            {
                expiresIn: "7d"
            }
        );

        res.json({
            message: "Login successful",
            token,
            user: {
                id: user.user_id,
                full_name: user.full_name,
                email: user.email,
                role: user.role_name
            }
        });

    } catch (err) {
        console.error(err);

        res.status(500).json({
            message: "Server error"
        });
    }
});

// Get current user profile
app.get("/users/me", authenticate, async (req, res) => {
    try {
        const [rows] = await db.query(
            `SELECT u.user_id, u.full_name,
                    u.email, r.role_name
             FROM users u
             JOIN roles r ON u.role_id = r.role_id
             WHERE u.user_id = ?`,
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

// Update current user profile
app.put("/users/me", authenticate, async (req, res) => {
    const { full_name, email } = req.body;

    if (!full_name || full_name.trim().length < 3) {
        return res.status(400).json({
            message: "Full name must be at least 3 characters"
        });
    }

    if (!email || !/^\S+@\S+\.\S+$/.test(email.trim())) {
        return res.status(400).json({
            message: "Invalid email"
        });
    }

    try {
        await db.query(
            `UPDATE users
             SET full_name = ?, email = ?
             WHERE user_id = ?`,
            [
                full_name.trim(),
                email.trim().toLowerCase(),
                req.user.id
            ]
        );

        res.json({
            message: "Profile updated"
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

// Start server - must be at the end
const PORT = process.env.PORT || 3001;

app.listen(PORT, '0.0.0.0', () => {
    console.log(`Server running on http://localhost:${PORT}`);
});