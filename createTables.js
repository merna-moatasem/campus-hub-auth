const db = require("./db");

async function run() {
  const [users] = await db.query("SELECT user_id FROM users LIMIT 1");

  await db.query(
    "INSERT INTO announcements (title, content, course_id, created_by) VALUES (?, ?, NULL, ?)",
    ["Test Announcement", "Hello students, this is a test", users[0].user_id]
  );

  console.log("Announcement added");
  process.exit(0);
}

run().catch((err) => {
  console.error(err.sqlMessage || err.message);
  process.exit(1);
});