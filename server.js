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

if (!process.env.JWT_SECRET) {
 throw new Error("JWT_SECRET is missing from.env");
}

app.get("/", (req, res) => {
 res.send("Campus Hub API is Running!");
});

app.get("/login", (req, res) => {
 res.sendFile(path.join(__dirname, "login.html"));
});

app.use("/auth", authRouter);

app.get("/users/me", authenticate, async (req, res) => {
 try {
 const [rows] = await db.query(
 `SELECT users.user_id, users.full_name, users.email,
 roles.role_name
 FROM users
 JOIN roles ON users.role_id = roles.role_id
 WHERE users.user_id = ?`,
 [req.user.id]
 );

 if (rows.length === 0) {
 return res.status(404).json({ message: "User not found" });
 }

 res.json(rows[0]);
 } catch (error) {
 res.status(500).json({ message: error.message });
 }
});

app.put("/users/me", authenticate, async (req, res) => {
 try {
 const { full_name, email } = req.body;

 if (!full_name || !email) {
 return res.status(400).json({
 message: "Name and email are required"
 });
 }

 await db.query(
 `UPDATE users
 SET full_name = ?, email = ?
 WHERE user_id = ?`,
 [full_name, email, req.user.id]
 );

 res.json({ message: "Profile updated successfully" });
 } catch (error) {
 res.status(500).json({ message: error.message });
 }
});

app.use("/announcements", announcementsRouter);
app.use("/api", require("./courses"));
app.use("/", require("./events"));

const { authorize, authenticate: checkToken } = require("./middleware/auth");
app.use("/admin", require("./routes/adminRoutes")(db, checkToken, authorize));
app.use("/grades", require("./routes/gradesRoutes")(db, checkToken, authorize));
app.use("/uploads", express.static(path.join(__dirname, "uploads")));

const PORT = process.env.PORT || 3001;

app.listen(PORT, "0.0.0.0", () => {
 console.log(`Server is running on port ${PORT}`);
});