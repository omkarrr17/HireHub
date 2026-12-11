# HireHub - AI Coding Instructions

## 1. Project Overview
HireHub is a Job Recruitment Management System.

## 2. Technology Stack
- Java 21
- Spring Boot 3.2.5
- Maven
- MySQL database: hirehub_db
- Spring Security
- JWT Authentication
- BCrypt Password Encryption
- Spring Data JPA
- REST APIs

## 3. Existing Package Structure
Base package: com.HireHub

Packages:
- config
- controller
- dto
- entity
- exception
- repository
- service

Follow the existing package structure.

## 4. Completed Features
The following features have been implemented and tested:

- Candidate and recruiter registration/login
- BCrypt password encryption
- JWT authentication
- Spring Security configuration
- Role-based authorization
- Job CRUD APIs
- Recruiter job ownership checks
- Candidate job applications
- Duplicate application prevention
- Recruiter application listing
- Accept/reject application status
- ApplicationResponse DTO
- JobRequest and JobResponse DTOs
- Global exception handling
- Job search by title
- Job filtering by location
- Job filtering by employment type
- Company search
- Advanced job search
- Salary range filtering
- Pagination and sorting

## 5. Coding Rules
- Inspect existing code before editing.
- Do not rewrite completed features unnecessarily.
- Preserve existing APIs.
- Preserve JWT and Spring Security functionality.
- Use DTOs for request and response data.
- Follow existing naming conventions.
- Avoid unnecessary dependencies.
- Do not expose passwords or JWT secrets.
- Explain planned changes before implementation.
- Do not make destructive database changes without approval.
- Build and test after implementation.

## 6. Current Development Phase
Candidate Profile Management.

## 7. Candidate Profile Requirements
Implement:

- View candidate profile.
- Create candidate profile.
- Update candidate profile.
- Store phone number.
- Store location.
- Store professional headline.
- Store professional summary.
- Store skills.
- Add education records.
- Add work experience records.
- Restrict candidate operations to the authenticated candidate.

## 8. Existing CandidateProfile Entity
CandidateProfile.java has been created.

Fields:
- id
- user
- phone
- location
- headline
- summary
- skills
- updatedAt

It has a one-to-one relationship with User.

## 9. Current Progress
CandidateProfile.java: Created successfully.

CandidateProfileRepository.java: Repository creation is the next task.

## 10. Important Instructions
Always inspect the actual source code before making changes.

Do not assume a feature is implemented merely because it appears in this document.

Preserve existing authentication, job management and application functionality.

Ask for approval before making major changes.