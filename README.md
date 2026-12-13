HireHub – Job Recruitment Management System

A full-stack job recruitment management platform designed to simplify and streamline the hiring process by connecting candidates, recruiters, and administrators through a centralized application.

Overview

HireHub is a web-based recruitment management system developed using Java, Spring Boot, React, and MySQL.

The platform provides role-based access for candidates, recruiters, and administrators. Candidates can explore job opportunities and manage their applications, recruiters can publish job openings and manage applications, and administrators can oversee the recruitment platform.

The project follows a layered backend architecture and uses RESTful APIs for communication between the frontend and backend.

Technology Stack

Backend

- Java 21
- Spring Boot 3.2.5
- Spring Security
- Spring Data JPA
- Hibernate ORM
- Maven
- JWT Authentication
- BCrypt Password Encryption

Frontend

- React.js
- JavaScript
- HTML5
- CSS3
- Axios
- React Router

Database

- MySQL

Development Tools

- IntelliJ IDEA
- Visual Studio Code
- Postman
- Swagger UI / OpenAPI
- Git
- GitHub
- GitHub Desktop

System Architecture

HireHub follows a client-server architecture.

React Frontend
      |
      | HTTP Requests / REST APIs
      |
      v
Spring Boot Backend
      |
      |-- Controllers
      |-- Services
      |-- Repositories
      |-- Security & JWT
      |-- DTOs
      |
      v
MySQL Database

User Roles and Modules

1. Candidate Module

Candidates can:

- Register and log in securely.
- Browse available job opportunities.
- View job details.
- Apply for job openings.
- View their submitted applications.
- Track application statuses.
- Access the candidate dashboard.

2. Recruiter Module

Recruiters can:

- Log in using recruiter credentials.
- Access the recruiter dashboard.
- Create and manage job postings.
- View applications received for their job openings.
- Review candidate applications.
- Accept or reject applications.
- Manage recruitment activities.

3. Administrator Module

The administrator module provides administrative access to the recruitment platform.

It is designed to support centralized platform management and administrative operations.

Core Features

Authentication and Authorization

- User registration and login.
- Password hashing using BCrypt.
- JWT-based authentication.
- Role-based authorization.
- Protected API endpoints.
- Stateless session management.
- Appropriate HTTP 401 and 403 error handling.

Job Management

- Create job postings.
- Retrieve job listings.
- Retrieve individual job details.
- Update job information.
- Delete job postings.
- Recruiter ownership validation.

Application Management

- Candidates can apply for jobs.
- Duplicate applications are prevented.
- Candidates can view their applications.
- Recruiters can view applications for their jobs.
- Recruiters can update application statuses.

Dashboard System

- Candidate dashboard.
- Recruiter dashboard.
- Administrator dashboard.
- Dashboard data integrated with backend APIs.

Database

The project uses MySQL as its relational database.

Primary database:

"hirehub_db"

Key entities include:

- User
- Job
- Application
- Candidate Profile
- Education
- Resume
- Work Experience

The backend uses Spring Data JPA and Hibernate for database operations and entity management.

Project Structure

HireHub/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/HireHub/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       ├── service/
│   │   │       └── validation/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│
├── frontend/
│   └── src/
│       ├── assets/
│       ├── components/
│       ├── pages/
│       └── services/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md

Installation and Setup

Prerequisites

Install the following:

- Java JDK 21
- Maven (or use the included Maven Wrapper)
- MySQL Server
- Node.js and npm
- Git

1. Clone the Repository

git clone https://github.com/omkarrr17/HireHub.git

cd HireHub

2. Configure the Database

Create the MySQL database:

CREATE DATABASE hirehub_db;

Configure your database connection in the backend application configuration.

Use your own local database username and password. Do not commit real credentials or JWT secrets to GitHub.

3. Run the Backend

From the project root directory:

Windows:

.\mvnw.cmd spring-boot:run

The backend runs at:

"http://localhost:8080"

4. Access Swagger UI

Open:

"http://localhost:8080/swagger-ui/index.html"

Swagger UI can be used to explore and test the backend REST APIs.

5. Run the Frontend

Open another terminal:

cd frontend

Install dependencies:

npm install

Start the React development server:

npm run dev

The frontend runs at:

"http://localhost:5173"

API Overview

The backend exposes RESTful endpoints for authentication, job management, and applications.

Module| Endpoint| Method
Authentication| "/api/auth/register"| POST
Authentication| "/api/auth/login"| POST
Jobs| "/api/jobs"| GET
Jobs| "/api/jobs"| POST
Jobs| "/api/jobs/{id}"| GET
Jobs| "/api/jobs/{id}"| PUT / DELETE
Applications| "/api/applications/jobs/{jobId}"| POST
Applications| "/api/applications/my"| GET
Applications| "/api/applications/recruiter"| GET
Applications| "/api/applications/{id}/status"| PUT

Security

Security is implemented using Spring Security and JWT authentication.

- BCrypt is used for password hashing.
- JWT tokens are used to authenticate API requests.
- Role-based access controls protect restricted operations.
- Recruiter ownership checks help prevent unauthorized job management.
- Stateless authentication is configured.
- Authentication and authorization failures are handled separately.

Testing

The backend APIs have been tested using:

- Swagger UI
- Postman

The frontend has been integrated with the backend REST APIs for authentication, job listings, and application workflows.

Future Enhancements

Potential improvements include:

- Advanced job search and filtering.
- Resume parsing and AI-based candidate matching.
- Email notifications for application updates.
- Recruiter analytics and reporting.
- Enhanced administrator controls.
- Cloud deployment.
- Automated testing and CI/CD integration.

Learning Outcomes

This project demonstrates practical experience with:

- Full-stack application development.
- REST API design and integration.
- Java and Spring Boot.
- React frontend development.
- Relational database management.
- JWT authentication and Spring Security.
- Role-based access control.
- Git and GitHub version control.

📸 Application Screenshots

Home Page

"HireHub Home" (screenshots/Home.png)

Login Page

"Login" (screenshots/Login.png)

Registration Page

"Register" (screenshots/Register.png)

Candidate Dashboard

"Candidate Dashboard" (screenshots/Candidate-Dashboard.png)

Recruiter Dashboard

"Recruiter Dashboard" (screenshots/Recruiter-Dashboard.png)

Recruiter Job Publishing

"Recruiter Job Publishing" (screenshots/Recruiter-Job%20Publishing.png)

Author

Omkar Prajapati

GitHub: https://github.com/omkarrr17

---

HireHub – Simplifying Recruitment Through Technology.
