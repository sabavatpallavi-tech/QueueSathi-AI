# 🎟️ QueueSathi AI

### AI-Powered Smart Queue Management System

QueueSathi AI is an intelligent queue management system designed to reduce waiting time, improve customer experience and simplify queue handling in banks, hospitals and government offices.

The system combines **Java Spring Boot, MySQL and Sarvam AI** to provide digital token booking, real-time queue tracking, voice-based interaction and multilingual support.

---

## 🚀 Problem Statement

Traditional queue management systems often involve:

- Long waiting lines.
- Manual token management.
- Difficulty tracking queue positions.
- Communication barriers for customers who speak different languages.
- Lack of real-time queue information.

## 💡 Our Solution

QueueSathi AI provides a digital platform where customers can book tokens, track their queue status and interact with an AI-powered assistant.

Administrators can manage queues, call the next customer and update service status through an admin dashboard.

---

## ✨ Key Features

### 👤 Customer Features

- **Digital Token Booking:** Generate tokens for Bank, Hospital and Government Office services.
- **Voice-Based Booking:** Book tokens using voice interaction.
- **AI Chatbot:** Interact with an AI assistant for assistance and token booking.
- **Live Token Tracking:** Check token status, people ahead and estimated waiting time.
- **Live Queue Display:** View current serving and waiting customers.
- **Multilingual Translation:** Translate messages between supported languages.
- **Speech Recognition:** Convert spoken language into text.

### 👨‍💼 Admin Features

- Secure admin login.
- Admin dashboard.
- View waiting, serving and completed customers.
- Call the next customer.
- Complete customer tokens.
- Monitor service-wise queues.
- Voice announcements in English, Telugu and Hindi.

### 🤖 Sarvam AI Integration

- **Saaras:** Speech-to-text recognition.
- **Bulbul:** Text-to-speech voice announcements.
- **Mayura:** Multilingual translation.
- **Sarvam 105B Conversations:** AI chatbot responses.

---

## 🛠️ Technologies Used

| Technology      | Purpose                                 |
| --------------- | --------------------------------------- |
| Java 21         | Backend programming                     |
| Spring Boot     | Backend framework and REST APIs         |
| Spring Security | Admin authentication                    |
| Spring Data JPA | Database operations                     |
| MySQL 8         | Database                                |
| HTML5           | Frontend structure                      |
| CSS3            | Frontend styling                        |
| JavaScript      | Frontend functionality                  |
| Sarvam AI       | Voice, translation and chatbot features |
| Maven           | Dependency management                   |

---

## 🏗️ Project Architecture

```text
QueueSathi-AI/
│
├── backend/
│   ├── src/main/java/com/queuesathi/queuesathi/
│   │   ├── QueuesathiApplication.java
│   │   ├── TokenController.java
│   │   ├── QueueToken.java
│   │   ├── QueueTokenRepository.java
│   │   ├── AdminController.java
│   │   ├── SecurityConfig.java
│   │   ├── SarvamController.java
│   │   ├── SaarasController.java
│   │   ├── MayuraController.java
│   │   └── SarvamChatController.java
│   │
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
└── frontend/
    ├── login.html
    ├── customer.html
    ├── index.html
    ├── admin.html
    ├── display.html
    ├── track.html
    ├── voice-booking.html
    ├── chatbot.html
    ├── mayura-test.html
    ├── saaras-test.html
    ├── style.css
    └── script.js
```

---

## ⚙️ Installation and Setup

### Prerequisites

Install the following before running the project:

- Java JDK 21
- MySQL 8
- Visual Studio Code
- Git
- Live Server extension in VS Code

### 1. Clone the Repository

```bash
git clone https://github.com/sabavatpallavi-tech/QueueSathi-AI.git
```

Navigate into the project:

```bash
cd QueueSathi-AI
```

### 2. Create the MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE queuesathi;
```

Configure your database connection in:

`backend/src/main/resources/application.properties`

Use your local MySQL username and password. Do not commit database passwords.

### 3. Configure Environment Variables

Configure the following environment variables before starting the backend:

```powershell
$env:SARVAM_API_KEY = "YOUR_SARVAM_API_KEY"

$env:QUEUESATHI_ADMIN_USERNAME = "admin"

$env:QUEUESATHI_ADMIN_PASSWORD_HASH = "YOUR_BCRYPT_PASSWORD_HASH"
```

Use a BCrypt password hash for the admin password. Never publish API keys, passwords or password hashes to GitHub.

### 4. Run the Backend

Open a terminal:

```powershell
cd backend
```

Run:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend runs at:

`http://localhost:8080`

### 5. Run the Frontend

1. Open the `frontend` folder in VS Code.
2. Open `login.html`.
3. Right-click and select **Open with Live Server**.

The frontend will normally run at:

`http://127.0.0.1:5500`

Make sure the backend is running before using the application.

---

## 🔗 Main API Endpoints

| Method | Endpoint                            | Description                |
| ------ | ----------------------------------- | -------------------------- |
| POST   | `/api/token`                        | Generate a new token       |
| GET    | `/api/tokens`                       | Retrieve all tokens        |
| GET    | `/api/token/{tokenNumber}`          | Get token details          |
| GET    | `/api/token/{tokenNumber}/position` | Track queue position       |
| GET    | `/api/service/{service}/queue`      | View service queue         |
| GET    | `/api/service/{service}/serving`    | View current serving token |
| GET    | `/api/queue/summary`                | Get queue summary          |
| POST   | `/api/service/{service}/next`       | Call next customer         |
| PUT    | `/api/token/{tokenNumber}/complete` | Complete a token           |
| POST   | `/api/admin/login`                  | Admin authentication       |
| POST   | `/api/sarvam/speak`                 | Generate speech            |
| POST   | `/api/sarvam/transcribe`            | Speech recognition         |
| POST   | `/api/sarvam/translate`             | Translate text             |
| POST   | `/api/sarvam/chat`                  | AI chatbot interaction     |

**Supported services:** Bank, Hospital and Government Office.

**Estimated waiting time:** The current system uses an average service time of 5 minutes per customer.

---

## 🔄 Application Workflow

1. The user opens the QueueSathi AI login page.
2. The admin logs in using admin credentials, or the customer continues without registration.
3. Customers access the customer dashboard.
4. Customers book tokens through the website, voice booking or chatbot.
5. Token information is stored in MySQL.
6. Customers track their queue position and estimated waiting time.
7. Administrators call the next customer and complete the service.
8. Queue information updates through the backend APIs.

---

## 🔮 Future Enhancements

- SMS and WhatsApp notifications.
- QR-code-based token verification.
- Advanced AI-based waiting time prediction.
- Multiple branch management.
- Cloud deployment.
- Customer feedback and analytics.
- Mobile application.

---

## 🎯 Project Objective

The main objective of QueueSathi AI is to make queue management smarter, faster and more accessible through AI-powered communication and digital token management.

## 👩‍💻 Developed By

**Pallavi Sabavath**

B.Tech – Computer Science and Engineering

GitHub: [https://github.com/sabavatpallavi-tech](https://github.com/sabavatpallavi-tech)

---

## 📄 License

This project is developed for educational and hackathon purposes.
