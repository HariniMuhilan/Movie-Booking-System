# 🎬 CineBook - Full Stack Movie Booking System

CineBook is a modern full-stack movie ticket booking application inspired by platforms like BookMyShow and Netflix.

Built using React, Java Servlets (JDBC), MySQL, and Apache Tomcat, the system supports movie browsing, theatre selection, seat booking, payment flow, booking history, and smart movie recommendations based on user booking behavior.

---

# 🚀 Features

## 🔐 Authentication
- User Registration
- User Login
- Session-based user flow

---

## 🎭 Movie Browsing
- Browse movies by mood
- Dynamic movie posters
- Responsive movie cards
- Netflix-style recommendations

---

## 🧠 Smart Recommendation System
Recommendations are generated using:
- User booking history
- Most frequently booked mood
- Mood-based movie filtering

### Example:
If a user books more action movies:
- John Wick
- Avengers
- Mad Max

The system automatically recommends similar movies.

---

## 🏙 Theatre & City Selection
Users can:
- Select city
- Select theatre
- View available movie shows

---

## 🎟 Seat Booking
- Interactive seat selection
- Real-time booked seat detection
- Available / Selected / Booked seat states
- Seat summary and payment flow

---

## 💳 Payment Module
- Booking confirmation flow
- Total price calculation
- Seat-wise booking storage

---

## 📜 Booking History
Users can view:
- Previous bookings
- Selected seats
- Booking timings
- Total amount

---

# 🛠 Tech Stack

## Frontend
- React.js
- CSS3
- React Router DOM
- Axios

## Backend
- Java Servlets
- JDBC

## Database
- MySQL

## Server
- Apache Tomcat

---

# 📂 Project Structure

```bash
MovieBookingSystem/
│
├── frontend/
│   ├── React Frontend
│
├── backend/
│   ├── Java Servlets
│   ├── JDBC Integration
│
├── database/
│   └── movie_booking_system.sql
│
└── README.md
