# BO-RE

A desktop app for managing school equipment borrow/return, built with Java Swing and MySQL. One undecorated, rounded-corner window with a custom pink/lavender "glass" UI — no OS titlebar, no separate windows per screen.

## Features

- **Accounts** — student self-signup; a single Teacher/Admin account is created automatically on first run (`admin` / `admin123` — change this immediately).
- **Borrow wizard** — pick a strand (ICT / EIM / H.E. / Caregiving) → pick an available item → fill in quantity and expected return date → review → confirm. Student ID and name are locked from the logged-in session.
- **Return** — return your own borrowed items from the dashboard, or as an admin, force-return anything system-wide.
- **Admin dashboard** — manage users, manage items (name, stock, strand), view every borrow/return record.
- **Student dashboard** — borrowed items, returned items, full activity log, password reset.
- **Onboarding** — a short skippable tutorial shown after signup, reopenable anytime from HELP in the nav bar.
- **Window controls** — minimize, maximize/restore (or double-click the nav bar), drag-to-move, close — all custom-drawn since the window has no OS chrome.

## Requirements

- Java 8+ (Swing, no external UI libraries)
- MySQL, with the [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) JDBC driver on the classpath
- Fonts are optional — the app looks for "Cormorant Garamond"/"Segoe Script"/"Ravie"/"Segoe UI" etc. and falls back to plain system fonts if they aren't installed, so nothing is required here.

## Database setup

Create a database and point `DatabaseHandler` at it (update `DB_URL`, `DB_USER`, `DB_PASSWORD` in `DatabaseHandler.java`):

```sql
CREATE DATABASE bore_library;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(64) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    student_id VARCHAR(50),
    strand VARCHAR(20),
    role ENUM('STUDENT', 'TEACHER_ADMIN') NOT NULL
);

CREATE TABLE items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    quantity_available INT NOT NULL DEFAULT 0,
    strand VARCHAR(20)
);

CREATE TABLE borrow_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    borrow_date VARCHAR(20) NOT NULL,
    expected_return VARCHAR(20) NOT NULL,
    actual_return VARCHAR(20),
    status ENUM('BORROWED', 'RETURNED') NOT NULL DEFAULT 'BORROWED',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (item_id) REFERENCES items(id)
);
```

The `strand` columns and `actual_return` are required by the current code — if you're upgrading an older database that predates the Borrow wizard redesign, run:

```sql
ALTER TABLE items ADD COLUMN strand VARCHAR(20) NULL;
ALTER TABLE borrow_records ADD COLUMN actual_return VARCHAR(20) NULL;
```

## Running it

Run `BoreApp.main()`. On first launch it creates the default admin account automatically (see above), sizes itself to the screen, and opens on the Home screen.

## Project layout

- **Screens** — `HomePanel`, `LoginPanel`, `SignupPanel`, `ForgotPasswordPanel`, `BorrowPanel`/`BorrowFlowPanel`, `DashboardPanel`, `AdminDashboardPanel`, `AboutDialog`, `TutorialDialog`
- **Dashboard tabs** — `BorrowedItemsPanel`, `ReturnedItemsPanel`, `AllLogsPanel`, `ResetPasswordPanel` (student); `ManageUsersPanel`, `ManageItemsPanel`, `AllBorrowRecordsPanel` (admin)
- **Data access** — `DatabaseHandler`, `ItemHandler`, `UserHandler`
- **Core** — `BoreApp` (entry point + navigation), `Session` (in-memory login state), `PasswordUtil` (SHA-256 hashing)
- **UI kit** — `UITheme`, `PillButton`, `TextActionButton`, `GlassPanel`, `BackgroundPanel`, `NavBar`, `Sidebar`, `IconTile`, `SelectableCard`, `CheckBadge`, `BubbleTitleLabel`, `DarkComboBoxUI`, `DashboardUI`

## Known limitations

- Passwords are hashed with unsalted SHA-256 — fine for a class project, not production-grade (bcrypt/Argon2 would be the real fix).
- `DatabaseHandler` has a hardcoded DB password in source — move this to a config file or environment variable before sharing the repo publicly.
- "Forgot password" requires the student to know their *current* password (no email/SMS verification) — it's a self-service reset, not a true recovery flow.
- Single-admin design: there is intentionally no "promote to admin" action, so there is exactly one Teacher/Admin account for the whole app.
