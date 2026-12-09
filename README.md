# Team Expense Manager

A full-stack web application that helps teams manage shared expenses, track spending, calculate balances, and settle payments efficiently.

## 📌 Project Overview

Team Expense Manager is designed to simplify expense sharing among friends, colleagues, and groups.

Users can create events, add members, record shared expenses, track individual contributions, view balances, and manage settlements through a centralized application.

The application provides a React-based frontend and a Spring Boot REST API backend, with MySQL used for data storage.

## ✨ Key Features

- **User Authentication:** Secure user registration and login using Spring Security and JWT.
- **User Management:** Manage user accounts and profile information.
- **Event Management:** Create events and manage event members.
- **Expense Management:** Add, update, view, and delete shared expenses.
- **Expense Splitting:** Track individual expense shares among event members.
- **Balance Tracking:** Calculate how much each member owes or should receive.
- **Settlement Management:** Manage payments between members to settle outstanding balances.
- **Dashboard:** View expense-related information and summaries.
- **Email Notifications:** Send email notifications for supported application activities.
- **API Documentation:** Explore and test REST APIs using Swagger UI.
- **Input Validation:** Validate incoming requests and handle application errors.

## 🛠️ Technology Stack

### Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Spring Validation
- Spring Mail
- Maven
- JWT Authentication

### Frontend
- React.js
- JavaScript
- HTML5
- CSS3
- Bootstrap
- Axios
- React Router
- Vite

### Database
- MySQL

### Development Tools
- Eclipse IDE
- Visual Studio Code
- MySQL Workbench
- Postman
- Swagger UI
- Git and GitHub

## 🏗️ Project Architecture

The application follows a three-tier architecture.

```text
                 React Frontend
                       |
                       | REST API Requests
                       |
                 Spring Boot Backend
                       |
          ---------------------------
          |            |            |
      Controllers   Services      Security
          |            |            |
          -------- Repositories -----
                       |
                    MySQL
```

### Architecture Components

1. **Presentation Layer:** React provides the user interface.
2. **Controller Layer:** Handles incoming HTTP requests and returns responses.
3. **Service Layer:** Contains business logic and application operations.
4. **Repository Layer:** Communicates with the database using Spring Data JPA.
5. **Security Layer:** Handles authentication and authorization using Spring Security and JWT.
6. **Database Layer:** MySQL stores users, events, expenses, event members, and related information.


## 🗄️ Database Design

The application uses MySQL to store and manage application data.

### Main Database Tables

| Table | Description |
|---|---|
| `users` | Stores user account information. |
| `events` | Stores event details. |
| `event_members` | Maps users to events. |
| `expenses` | Stores expense information. |
| `expense_splits` | Stores individual expense shares. |
| `settlements` | Stores settlement transactions. |

### Database Relationships

- One user can create multiple events.
- An event can have multiple members.
- Users can participate in multiple events.
- An event can contain multiple expenses.
- Each expense can have multiple expense splits.
- Settlements track payments between users.

## ⚙️ Backend Setup

Follow these steps to run the backend locally.

### Prerequisites

- Java Development Kit (JDK)
- Maven
- MySQL
- Eclipse IDE or IntelliJ IDEA

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/rahulchimarla/-team-expense-manager.git
```

**2. Navigate to the backend directory**

```bash
cd team-expense-manager
```

If your backend is inside a separate folder, navigate into that folder before running Maven.

**3. Configure environment variables**

Configure the following variables before starting the application:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
JWT_SECRET
MAIL_USERNAME
MAIL_PASSWORD
```

Do not commit actual passwords, database credentials, or JWT secrets to GitHub.

**4. Run the application**

```bash
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### Swagger API Documentation

After starting the backend, access:

```text
http://localhost:8080/swagger-ui/index.html
```

## 💻 Frontend Setup

Follow these steps to run the React frontend locally.

### Prerequisites

- Node.js
- npm
- Visual Studio Code

### Steps

**1. Navigate to the frontend directory**

```bash
cd frontend
```

**2. Install dependencies**

```bash
npm install
```

**3. Configure the backend API URL**

Create a `.env` file inside the frontend directory:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

**4. Start the development server**

```bash
npm run dev
```

The frontend runs at the local URL displayed in your terminal, usually:

```text
http://localhost:5173
```

## 📡 API Documentation

The application provides RESTful APIs for managing users, events, expenses, balances, and settlements.

### API Base URL

```text
http://localhost:8080/api
```

### API Testing

Swagger UI is integrated into the backend for exploring and testing API endpoints.

**Swagger URL:**

```text
http://localhost:8080/swagger-ui/index.html
```

### Authentication

The application uses JWT-based authentication.

For protected endpoints:

1. Register a user.
2. Log in to obtain an authentication token.
3. Click the **Authorize** button in Swagger UI.
4. Enter your JWT Bearer token.
5. Execute the protected API requests.



## 🚀 Future Enhancements

- Docker containerization.
- Cloud deployment.
- Advanced dashboard analytics.
- PDF expense reports.
- Improved notification system.
- Additional expense filtering and pagination.
- Enhanced user experience and interface design.

## 👨‍💻 Developer

**Rahul Chimarla**

Java Full Stack Developer | Spring Boot | React | MySQL

GitHub: [rahulchimarla](https://github.com/rahulchimarla)
