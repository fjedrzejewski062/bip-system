# 🏛️ BIP System – Biuletyn Informacji Publicznej

BIP System is a full-stack Java Spring Boot + Thymeleaf web application designed for public institutions that need a modern Biuletyn Informacji Publicznej (Public Information Bulletin) platform.

The system provides structured content management (sections, subsections, articles), file attachments, role-based access control, audit logging, and optional two-factor authentication.

---

# ✨ Features

## 📰 Content Management System
- Hierarchical structure: Sections & Subsections
- Articles with full CRUD functionality
- File attachments for articles
- Rich text editor (TinyMCE integration)
- Visibility control (draft / published / hidden)

---

## 👤 Roles & Access Control

### 🛡 Admin panel
- Full system management
- User management (roles, banning, deletion)
- Content moderation (articles, sections, attachments)
- Access to audit logs

### ✍️ Editor panel
- Create and edit articles
- Manage assigned content
- Upload attachments
- Edit content using TinyMCE editor

### 👁 Public access
- Browse published articles
- View sections and subsections
- No authentication required for reading content

---

## 🔐 Authentication & Security
- Spring Security authentication system
- Role-based authorization (Admin / Editor / User)
- Optional Two-Factor Authentication (2FA)
- Email notifications support

---

## 📜 Audit Logging System
- Tracks CREATE / UPDATE / DELETE actions
- Visible in admin panel
- Stores user, action type and timestamp

---

## 📎 File Management
- Upload attachments to articles
- Local file storage (uploads/ directory)
- Files linked directly to articles

---

# 🧠 How it works
- Visitors can browse public information without login
- Editors manage and publish articles
- Admins manage users, content and system logs
- Articles support attachments and version tracking

---

# 🛠 Tech Stack
- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA (Hibernate)
- Thymeleaf
- MySQL
- H2 (development)
- Lombok
- JUnit 5
- Mockito
- Maven

---
# ⚙️ Configuration

The project requires a local `application.properties` file.

It is ignored in the repository for security reasons, so you need to create it manually:


src/main/resources/application.properties


---

## 🔐 Two-Factor Authentication (2FA)

The application supports optional 2FA.

To enable it, set the following property to `true`:

```properties
app.2fa.enabled=true
```
If set to false, the application works with standard authentication only.

---

## 📌 Note

Make sure to configure:

MySQL database connection
Mail settings (if needed for email features)

---

# ⚙️ How to run

## Clone repository
git clone https://github.com/your-user/bip.git
cd bip

## Setup database
- Install MySQL (XAMPP recommended)
- Create database: `bip`

## Run application
./mvnw spring-boot:run

## Open in browser
http://localhost:8080