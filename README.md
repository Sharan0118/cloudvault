# CloudVault – Secure Distributed File Storage System with Version Control and Deduplication

**CloudVault** is a complete **single-link** Spring Boot full-stack web application — a mini Google Drive where frontend and backend run together on **http://localhost:8080**. No React, Vite, Node.js, or separate frontend port required.

> **Tagline:** *Your files, secured, shared, and versioned.*

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 17, Spring Boot 3.2, Maven |
| Frontend | Thymeleaf, HTML, CSS, Vanilla JavaScript |
| Database | MySQL (`cloudvault_db`) |
| File Storage | Local `uploads/` folder |
| Architecture | Controller → Service → Repository → Entity |

---

## Features

| Feature | Description |
|---------|-------------|
| Hero Landing Page | Animated gradient hero, feature cards, CTA buttons |
| Dashboard | Upload zone, file cards/table, search & filter |
| File Upload | Drag-and-drop, PDF/images/DOC/TXT/ZIP up to 100MB |
| Version Control | Same filename → v1, v2, v3… |
| SHA-256 Deduplication | Identical content stored once on disk |
| File Sharing | Public share links via unique `shareCode` |
| File Preview | Images, text, and PDF in browser |
| Storage Analytics | Logical vs physical storage, savings, dedup count |
| Activity Log | UPLOAD, DOWNLOAD, DELETE, SHARE_ACCESS, PREVIEW |
| Permissions | OWNER / VIEWER (default OWNER) |

---

## Project Structure

```
src/main/java/com/example/cloudvault/
├── CloudVaultApplication.java
├── controller/
│   ├── HomeController.java      → GET /
│   └── FileController.java      → dashboard, upload, download, etc.
├── entity/
│   ├── FileData.java
│   ├── ActivityLog.java
│   ├── ActivityAction.java
│   └── Permission.java
├── repository/
│   ├── FileRepository.java
│   └── ActivityLogRepository.java
└── service/
    ├── FileService.java
    ├── ActivityLogService.java
    └── StorageAnalytics.java

src/main/resources/
├── application.properties
├── templates/                   ← Thymeleaf pages (served by Spring Boot)
│   ├── index.html
│   ├── dashboard.html
│   ├── share.html
│   └── preview.html
└── static/                      ← CSS & JS (served by Spring Boot)
    ├── css/style.css
    └── js/script.js
```

---

## API Routes (All on port 8080)

| Method | Route | Description |
|--------|-------|-------------|
| GET | `/` | Hero landing page |
| GET | `/dashboard` | File dashboard + analytics + activity |
| POST | `/upload` | Upload file |
| GET | `/download/{id}` | Download file |
| GET | `/delete/{id}` | Delete file version |
| GET | `/share/{shareCode}` | Public share page |
| GET | `/share/{shareCode}/download` | Public download |
| GET | `/preview/{id}` | File preview page |
| GET | `/preview/{id}/inline` | Inline bytes for preview |

---

## Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 1. Create Database

```sql
CREATE DATABASE IF NOT EXISTS cloudvault_db;
```

### 2. Configure MySQL Password

Edit `src/main/resources/application.properties` and replace the placeholder:

```properties
spring.datasource.password=YOUR_PASSWORD_HERE
```

Change `YOUR_PASSWORD_HERE` to your actual MySQL root password.

### 3. Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

### 4. Open Application

| Page | URL |
|------|-----|
| Home | http://localhost:8080/ |
| Dashboard | http://localhost:8080/dashboard |

**Everything runs on this single URL.** Spring Boot serves Thymeleaf HTML pages and static CSS/JS — no second server.

---

## Demo Flow (Final-Year Presentation)

1. Open **http://localhost:8080** — show hero page and explain single-stack architecture
2. Go to **Dashboard** — point out storage analytics cards (all zeros initially)
3. **Upload** a PDF via drag-and-drop — show success message and activity log
4. **Re-upload** same filename — show version v2
5. **Upload identical content** again — show **Deduplicated** badge and increased "Storage Saved"
6. **Preview** an image or text file in browser
7. **Share** — copy link, open in incognito, download
8. **Search** files by name on dashboard
9. **Delete** a version — explain safe delete when paths are shared

---

## Resume Points

- Built **CloudVault**, a secure distributed file storage system using **Spring Boot**, **Thymeleaf**, and **MySQL**
- Implemented **file versioning** with automatic version increment on same-filename re-upload
- Designed **SHA-256 content deduplication** reducing physical disk usage while preserving metadata
- Developed **storage analytics dashboard** showing logical vs physical storage and savings
- Added **file preview** (images, text, PDF) and **activity audit log** for file operations
- Created **public share links** with unique codes for passwordless file distribution
- Delivered a **responsive glassmorphism UI** with drag-and-drop upload — single deployable JAR on port 8080

---

## Future Enhancements

- User login and JWT authentication
- Cloud deployment (Docker, AWS EC2)
- AWS S3 object storage backend
- Role-based access control (RBAC)
- Multi-node distributed storage
- File encryption at rest (AES-256)
- Mobile app (Flutter / React Native)

---

## License

Educational / final-year project use.
