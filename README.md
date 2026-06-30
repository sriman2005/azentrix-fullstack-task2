# Multi-User Task Management System (Mini Trello) 🚀

A lightweight, self-hostable task collaboration tool designed for remote teams. This system serves as a "Mini Trello", allowing teams to manage projects via Kanban boards, assign tasks, set priorities, and see updates in real-time.

## ✨ Features

- **Authentication**: Secure JWT-based registration and login system.
- **Kanban Boards**: Create multiple boards (e.g., "Engineering", "Marketing") to manage different scopes of work.
- **Interactive UI**: Fully draggable cards and columns with a beautiful, premium glassmorphism dark-mode UI.
- **Task Management**: Cards support titles, descriptions, due dates, priority tags (Low, Medium, High, Urgent), and assigning specific users.
- **Real-time Updates**: WebSockets integration ensures that when two users are on the same board, they see each other's updates (card moves, edits, deletions) instantly.
- **Role-Based Access Control**: 
  - **Admins** have global oversight, a dedicated dashboard to manage users, and can view/delete any board in the system.
  - **Members** are restricted to their own boards and can only manage (edit/delete) cards they created or are assigned to.

## 🛠️ Technology Stack

### Frontend
- **React.js** (Bootstrapped with Vite)
- **@hello-pangea/dnd** for highly performant drag-and-drop mechanics.
- **Vanilla CSS** utilizing modern glassmorphism, CSS variables, and flex/grid layouts.
- **Axios** for API communication.
- **SockJS & StompJS** for real-time WebSocket communication.

### Backend
- **Java Spring Boot 3.x**
- **Spring Security & JWT** for robust authentication and endpoint protection.
- **Spring Data JPA** for database interactions.
- **Spring WebSocket** for real-time event broadcasting.
- **H2 Database** (In-memory) configured for quick setup and testing. (Easily swappable to PostgreSQL/MySQL via `application.yml`).

## 🚀 Getting Started

### Prerequisites
- Node.js (v16 or higher)
- Java 17+
- Maven

### 1. Start the Backend (Spring Boot)
Navigate into the `backend` directory and run the application:
```bash
cd backend
mvn spring-boot:run
```
The backend server will start on `http://localhost:8080`.

### 2. Start the Frontend (Vite/React)
Open a new terminal, navigate to the `frontend` directory, install dependencies, and start the development server:
```bash
cd frontend
npm install
npm run dev
```
The frontend application will be available at `http://localhost:5173`.

## 🔒 Default Test Accounts
If you need to quickly test the application, you can register a new account, or use the following default accounts (if pre-populated by your DB seeder):
- **Admin**: Create a user and manually promote them via the database, or use the UI if another Admin exists.

## 🤝 Contributing
Contributions, issues, and feature requests are welcome! Feel free to check the issues page.

---
*Built as a Full-Stack assessment task.*
