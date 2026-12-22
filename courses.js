const express = require("express");
const multer = require("multer");
const path = require("path");
const fs = require("fs");
const db = require("./db");
const { authenticate, authorize } = require("./middleware/auth");

const router = express.Router();
const uploadsDir = path.join(__dirname, "uploads");
fs.mkdirSync(uploadsDir, { recursive: true });

const storage = multer.diskStorage({
    destination: function (req, file, cb) {
        cb(null, uploadsDir);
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

// عرض جميع الكورسات
router.get("/courses", async (req, res) => {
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
router.get("/courses/:id/materials", async (req, res) => {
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
router.post(
    "/courses/:id/materials",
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
router.delete(
    "/materials/:id",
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
                uploadsDir,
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
module.exports = router;
