# Stanzin-vicky-
first repository on github
📚 Advanced Library Information System (LibraryApp)

A monolithic Java Swing desktop application backed by an embedded SQLite database (advanced_library.db). Built with the Nimbus Look-and-Feel, it automates library operations for both students and administrators.

✨ Key Features

Student Portal: Self-registration (with regex password validation), live book catalog search, book borrowing/returning, overdue fine payment, and instant login reminder popups.

Admin Portal: Add/remove catalog books, audit active loans, view registered students, track overdue dues, inspect payment logs, and dispatch instant student notifications.

🛠️ Tech Stack

Core: Java SE (javax.swing, java.awt, java.sql, java.time)

UI: Java Swing (Nimbus L&F, CardLayout, JTabbedPane)

Database: SQLite (jdbc:sqlite:advanced_library.db) via SQLite JDBC

🗄️ Database Schema

Automatically initialized on startup (initDatabase()):

users — Accounts & roles (student / admin)

categories — Book categories (Programming, Core CS, Networking, Math, ECE)

catalog — Book inventory & available_qty tracking

active_issues — Borrowed books, issue dates, and due dates

notifications — Admin-to-student reminder queue (is_read flag)

payments_log — Overdue fine settlement audit trail

🚀 Quick Start

Compile (ensure sqlite-jdbc.jar is in your classpath):

javac -cp ".;sqlite-jdbc.jar" LibraryApp.java


(Use : instead of ; on Linux/macOS)

Run:

java -cp ".;sqlite-jdbc.jar" LibraryApp
