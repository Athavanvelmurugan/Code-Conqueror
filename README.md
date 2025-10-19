# 💻 CodeConqueror — DSA Practice Platform

> **A full-stack web application to practice and track Data Structures & Algorithms problems.**  
> Built with **Java 17, Spring Boot, MySQL, HTML/CSS/JS, Bootstrap**, featuring **user registration, problem dashboard, progress tracking, and statistics**.

---

## 📸 Project Screenshots

| Login/Register | Dashboard | Problem Stats |
|----------------|-----------|---------------|
| ![Login](Assests/Login.png) | ![Dashboard](Assests/DashBoard.png) | ![Stats](Assests/Profile.png) |

---

## 🎥 Live Demo
> Watch the full system in action:

<div align="center">
  <video src="Assests/Code Conqueror Demo.mp4" autoplay loop muted width="600"></video>
</div>

---

## 🧩 System Architecture Overview

**Core Flows**
- **User Registration & Login** → Secure authentication with BCrypt hashing  
- **Dashboard** → Display all DSA problems with filters by category & difficulty  
- **Progress Tracking** → Update problem status (SOLVED/PENDING)  
- **Statistics** → Track solved, pending, and total problems per user  

---

## ⚙️ Technology Stack

| Layer | Technology | Purpose |
|-------|-------------|---------|
| Backend | Java 17 + Spring Boot | REST API + business logic |
| Database | MySQL | Store users, problems, and progress |
| ORM | Spring Data JPA | Entity ↔ Table mapping |
| Frontend | HTML, CSS, JavaScript, Bootstrap | Responsive UI for dashboard & stats |
| Security | Spring Security + BCrypt | Password hashing & authentication |
| Build Tool | Maven | Dependency management |

---

## 🧱 Backend Components

| Component | Description |
|-----------|-------------|
| **User Entity** | Stores user info (id, username, password, created_at) |
| **Problem Entity** | Stores DSA problems (id, title, LeetCode number, category, difficulty, URL) |
| **UserProgress Entity** | Tracks user problem status (SOLVED / PENDING) |
| **Repositories** | CRUD operations for User, Problem, UserProgress |
| **Services** | Core logic for authentication, problem retrieval, progress updates |
| **Controllers** | REST endpoints (`/api/auth`, `/api/problems`, `/api/progress`) |

---

## ⚙️ Setup Instructions

### 🔧 Backend (Spring Boot)

```bash
# Clone the repository
git clone https://github.com/yourusername/codeconqueror.git

# Navigate to project directory
cd codeconqueror

# Configure MySQL
# Create database: dsa_practice
# Run schema SQL from Assets/dsa_schema.sql

# Build and run application
mvn clean install
mvn spring-boot:run
```

### 🌐  **Frontend** 

```bash
# Open frontend
cd src/main/resources/static
open index.html
# Or use VS Code Live Server

```



## 👨‍💻 **Author**

**Athavan V**  
💼 Java | Spring Boot | MySQL | SOFTWARE DEVELOPER 

📧 **Contact Me:**  
- 🌐 [LinkedIn](https://www.linkedin.com/in/athavan-v/)  
- 💻 [GitHub](https://github.com/Athavanvelmurugan)

