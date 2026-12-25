# QueueSathi AI

**AI-powered smart queue management system**

QueueSathi AI aims to reduce waiting time and improve customer experiences in places such as banks, hospitals, and government offices.

## Problem Statement

Traditional queue systems often involve long waiting times, physical queues, and a lack of information about token status.

## Our Solution

QueueSathi AI provides a digital token management system that allows customers to book tokens and check their queue position and estimated waiting time.

## Features

- Digital token generation
- Customer name and service registration
- Real-time queue status
- Estimated waiting time
- Queue position tracking
- Next customer management
- Token completion
- Voice announcements using Sarvam AI Text-to-Speech (Bulbul)

## Technology Stack

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- MySQL

**Frontend**
- HTML
- CSS
- JavaScript

**AI Integration**
- Sarvam AI Bulbul Text-to-Speech

## Supported Services

- Bank
- Hospital
- Government Office

## Backend API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/token` | Generate a token |
| GET | `/api/tokens` | View all tokens |
| GET | `/api/token/{tokenNumber}/position` | Check queue position |
| POST | `/api/service/{service}/next` | Call next customer |
| GET | `/api/service/{service}/serving` | View serving customer |
| PUT | `/api/token/{tokenNumber}/complete` | Complete a token |
| POST | `/api/sarvam/speak` | Generate voice announcement |

## Project Structure

```text
QueueSathi-AI/
├── backend/
│   ├── src/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
├── frontend/
│   ├── index.html
│   ├── style.css
│   └── script.js
└── .gitignore
```

## Future Enhancements

- Multilingual voice announcements
- Live queue updates
- Admin dashboard
- Customer notifications
- Improved queue analytics

## Team Project

Developed as a hackathon project.

---

**QueueSathi AI – Making queues smarter and waiting easier.**
