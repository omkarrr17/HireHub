# HireHub - Project Development Handover

## Project Information

Project Name: HireHub - Job Recruitment Management System

Technology:
- Java 21
- Spring Boot 3.2.5
- Maven
- MySQL
- Spring Security
- JWT
- BCrypt
- Spring Data JPA

Database Name: hirehub_db

Base Package: com.HireHub

## Existing Entities

### User
- id
- fullname
- email
- password
- role
- createdAt

Roles:
- CANDIDATE
- RECRUITER

### Job
- id
- title
- description
- location
- employmentType
- salary (Double)
- companyName
- createdAt
- recruiter

### Application
Existing candidate job application entity.

### CandidateProfile
- id
- user
- phone
- location
- headline
- summary
- skills
- updatedAt

## Completed Backend Features

1. Registration and login.
2. BCrypt password hashing.
3. JWT token authentication.
4. Spring Security.
5. Candidate and recruiter role restrictions.
6. Job CRUD operations.
7. Recruiter ownership validation.
8. Candidate job application.
9. Duplicate application prevention.
10. Recruiter application listing.
11. Application acceptance and rejection.
12. Application DTO implementation.
13. Global exception handling.
14. Job search and filtering.
15. Advanced job search.
16. Salary range filtering.
17. Pagination and sorting.

These features were tested in Postman with successful responses.

## Current Development Phase

Candidate Profile Management.

CandidateProfile.java has been created successfully.

## Next Implementation Tasks

1. CandidateProfileRepository.
2. Candidate profile request and response DTOs.
3. CandidateProfileService.
4. CandidateProfileController.
5. View candidate profile API.
6. Create/update candidate profile APIs.
7. Education management.
8. Work experience management.
9. Resume PDF upload and download.

## Later Development Phases

- Recruiter dashboard.
- Application management enhancements.
- Admin module.
- JUnit and Mockito tests.
- Swagger/OpenAPI documentation.
- React frontend.
- Backend and frontend deployment.
- GitHub README and documentation.

## Development Instructions

- Continue from existing implementation.
- Never restart project setup.
- Inspect actual files before editing.
- Preserve all completed APIs.
- Maintain security and ownership checks.
- Explain implementation changes.
- Run Maven build and tests.
- Verify APIs using Postman.

## Immediate Next Task

Inspect CandidateProfileRepository.java.

If it has not been created, create it with a method to retrieve a profile by its associated User ID.

Then continue Candidate Profile Management.