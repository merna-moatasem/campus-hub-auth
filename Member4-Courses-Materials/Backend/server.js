require("dotenv").config();

const express = require("express");
const cors = require("cors");
const db = require("./db");
const multer = require("multer");
const path = require("path");
const fs = require("fs");
const { authenticate, authorize } = require("./middleware/auth");
require("dotenv").config();

const app = express();
app.use("/uploads", express.static("uploads"));
const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, "uploads/");
    },
    filename: function (req, file, cb) {
        const uniqueName = Date.now() + path.extname(file.originalname);
        cb(null, uniqueName);
    }
});

const upload = multer({
    storage: storage,
    limits: {
        fileSize: 10 * 1024 * 1024
    },
    fileFilter: function (req, file, cb) {
        if (file.mimetype === "application/pdf") {
            cb(null, true);
        } else {
            cb(new Error("Only PDF files are allowed"));
        }
    }
});

app.use(cors());
app.use(express.json());
app.use((req, res, next) => {
    console.log("REQUEST:", req.method, req.url);
    next();
});

// اختبار السيرفر
app.get("/", (req, res) => {
    res.send("CampusHub Backend is Running!");
});

// عرض جميع الكورسات
app.get("/api/courses", async (req, res) => {
    try {
        const [courses] = await db.query(
            "SELECT * FROM courses"
        );

        res.json(courses);
    } catch (error) {
        console.error(error);
        res.status(500).json({
            message: "Failed to get courses"
        });
    }
});
// عرض المواد الخاصة بكورس معين
app.get("/api/courses/:id/materials", async (req, res) => {
    try {
        const courseId = req.params.id;

        const [materials] = await db.query(
            "SELECT * FROM materials WHERE course_id = ?",
            [courseId]
        );

        res.json(materials);

    } catch (error) {
        console.error(error);

        res.status(500).json({
            message: "Failed to get materials"
        });
    }
});
// رفع ملفات PDF للـ Instructor فقط
app.post(
    "/api/courses/:id/materials",
    authenticate,
    authorize("Instructor"),
    upload.single("file"),
    async (req, res) => {
        try {
            if (!req.file) {
                return res.status(400).json({
                    message: "Please upload a PDF file"
                });
            }

            const courseId = Number(req.params.id);
            const title = req.body.title?.trim();

            if (!Number.isInteger(courseId) || courseId <= 0 || !title) {
                await require("fs").promises.unlink(req.file.path);

                return res.status(400).json({
                    message: "Valid course ID and title are required"
                });
            }

            const [result] = await db.query(
                `INSERT INTO materials
                (course_id, title, file_name, file_type)
                VALUES (?, ?, ?, ?)`,
                [
                    courseId,
                    title,
                    req.file.filename,
                    "PDF"
                ]
            );

            res.status(201).json({
                message: "Material uploaded successfully",
                materialId: result.insertId,
                fileName: req.file.filename
            });

        } catch (error) {
            console.error(error);

            if (req.file) {
                await require("fs").promises.unlink(req.file.path)
                    .catch(() => {});
            }

            res.status(500).json({
                message: "Failed to upload material"
            });
        }
    }
);
// حذف محاضرة للـ Instructor فقط
app.delete(
    "/api/materials/:id",
    authenticate,
    authorize("Instructor"),
    async (req, res) => {
        try {
            const materialId = Number(req.params.id);

            if (!Number.isInteger(materialId) || materialId <= 0) {
                return res.status(400).json({
                    message: "Valid material ID is required"
                });
            }

            const [rows] = await db.query(
                "SELECT file_name FROM materials WHERE id = ?",
                [materialId]
            );

            if (rows.length === 0) {
                return res.status(404).json({
                    message: "Material not found"
                });
            }

            const fileName = rows[0].file_name;

            await db.query(
                "DELETE FROM materials WHERE id = ?",
                [materialId]
            );

            const filePath = path.join(
                __dirname,
                "uploads",
                path.basename(fileName)
            );

            await fs.promises.unlink(filePath).catch((error) => {
                if (error.code !== "ENOENT") {
                    console.error("Failed to delete PDF file:", error);
                }
            });

            res.json({
                message: "Material deleted successfully",
                materialId
            });

        } catch (error) {
            console.error(error);
            res.status(500).json({
                message: "Failed to delete material"
            });
        }
    }
);
console.log("DELETE ROUTE LOADED");

const PORT = 3000;

app.listen(PORT, "0.0.0.0", () => {
    console.log(`CampusHub Server is running on port ${PORT}`);
});
setInterval(() => {
    console.log("Server is still running...");
}, 5000);