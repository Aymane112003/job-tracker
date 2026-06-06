# Job Tracker API

Job Tracker is a Java Spring Boot backend API designed to help track a job search process.

The goal of this project is to manage companies, job offers, applications, interviews, follow-ups, and dashboard statistics in one clean backend application.

This project was built as a complete backend portfolio project using Spring Boot, REST APIs, JPA, validation, tests, Swagger documentation, and a feature-based architecture.

---

## Project Objective

The application helps answer practical job-search questions such as:

- Where did I apply?
- What is the current status of each application?
- When is my next interview?
- Who should I follow up with?
- How many applications are still in progress?

---

## Features

### Company Management

The API allows managing companies.

Available actions:

- Create a company
- List all companies
- Get a company by id
- Update a company
- Delete a company

Stored information:

- Name
- City
- Website

---

### Job Offer Management

The API allows managing job offers linked to companies.

Available actions:

- Create a job offer linked to a company
- List all job offers
- Get a job offer by id
- List job offers by company
- Update a job offer
- Delete a job offer

Stored information:

- Title
- Description
- Technologies
- Salary
- Company

---

### Application Management

The API allows managing job applications linked to job offers.

Available actions:

- Create an application
- List all applications
- Get an application by id
- List applications by status
- Update an application
- Update only the application status
- Delete an application

Available statuses:

```text
ENVOYEE
ENTRETIEN_RH
ENTRETIEN_TECH
REFUSEE
ACCEPTEE
```

---

### Interview Management

The API allows tracking interviews linked to job applications.

Available actions:

- Create an interview
- List all interviews
- Get an interview by id
- List interviews by application
- Update an interview
- Delete an interview

Available interview types:

```text
RH
TECHNIQUE
MANAGER
AUTRE
```

Stored information:

- Interview date and time
- Interview type
- Notes
- Related application

---

### Follow-up Management

The API allows planning and tracking follow-ups linked to applications.

Available actions:

- Create a follow-up
- List all follow-ups
- Get a follow-up by id
- List follow-ups by application
- List follow-ups to do
- Mark a follow-up as done or not done
- Update a follow-up
- Delete a follow-up

A follow-up is considered "to do" when:

```text
done = false
plannedDate <= today
```

---

### Dashboard

The dashboard provides useful statistics about the job search process.

Available information:

- Total number of applications
- Number of applications in progress
- Number of accepted applications
- Number of rejected applications
- Number of follow-ups to do
- Number of upcoming interviews
- Applications grouped by status
- Applications currently in progress
- Upcoming interviews
- Follow-ups to do

---

## Tech Stack

- Java 21
- Spring Boot 4.0.6
- Spring WebMVC
- Spring Data JPA
- Hibernate
- H2 Database
- Bean Validation
- Lombok
- Swagger / OpenAPI
- JUnit 5
- Mockito
- MockMvc
- Maven

---

## Architecture

The project uses a feature-based architecture.

```text
src/main/java/org/aymane/jobtracker
├── common
│   ├── config
│   └── exception
├── company
│   └── dto
├── joboffer
│   └── dto
├── jobapplication
│   └── dto
├── interview
│   └── dto
├── followup
│   └── dto
└── dashboard
    └── dto
```

Each feature contains its own:

- Entity
- Repository
- Service
- Controller
- DTOs
- Tests

This keeps the codebase clear, scalable, and easy to maintain.

---

## Main Domain Model

The main relationships are:

```text
Company 1 —— * JobOffer
JobOffer 1 —— * JobApplication
JobApplication 1 —— * Interview
JobApplication 1 —— * FollowUp
```

In simple terms:

- A company can have many job offers.
- A job offer can have many applications.
- An application can have many interviews.
- An application can have many follow-ups.

---

## Requirements

Before running the project, make sure you have:

- Java 21 or higher
- Maven
- Git

The project also includes the Maven wrapper, so you can use:

```bash
./mvnw
```

or on Windows:

```bash
mvnw.cmd
```

---

## Run the Application

From the project root:

```bash
mvn spring-boot:run
```

Or with the Maven wrapper:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```bash
.\mvnw.cmd spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

---

## Run Tests

To run all tests:

```bash
mvn clean test
```

Or with the Maven wrapper:

```bash
./mvnw clean test
```

On Windows PowerShell:

```bash
.\mvnw.cmd clean test
```

The test suite includes:

- Service unit tests
- Controller tests with MockMvc
- Validation tests
- Error handling tests

---

## Swagger / OpenAPI

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

The OpenAPI JSON is available at:

```text
http://localhost:8080/v3/api-docs
```

Swagger allows you to:

- View all endpoints
- Inspect request bodies
- Inspect response models
- Test the API from the browser

---

## H2 Database Console

The H2 console is available at:

```text
http://localhost:8080/h2-console
```

Connection settings:

```text
JDBC URL: jdbc:h2:mem:jobtrackerdb
User: sa
Password:
```

The password is empty.

Because the database is in memory, data is reset every time the application stops.

---

## API Endpoints

### Companies

```http
GET    /companies
GET    /companies/{id}
POST   /companies
PUT    /companies/{id}
DELETE /companies/{id}
```

---

### Job Offers

```http
GET    /job-offers
GET    /job-offers/{id}
GET    /job-offers/company/{companyId}
POST   /job-offers
PUT    /job-offers/{id}
DELETE /job-offers/{id}
```

---

### Applications

```http
GET    /applications
GET    /applications/{id}
GET    /applications/status/{status}
POST   /applications
PUT    /applications/{id}
PATCH  /applications/{id}/status
DELETE /applications/{id}
```

---

### Interviews

```http
GET    /interviews
GET    /interviews/{id}
GET    /interviews/application/{applicationId}
POST   /interviews
PUT    /interviews/{id}
DELETE /interviews/{id}
```

---

### Follow-ups

```http
GET    /follow-ups
GET    /follow-ups/{id}
GET    /follow-ups/application/{applicationId}
GET    /follow-ups/todo
POST   /follow-ups
PUT    /follow-ups/{id}
PATCH  /follow-ups/{id}/done
DELETE /follow-ups/{id}
```

---

### Dashboard

```http
GET /dashboard/summary
GET /dashboard/applications-by-status
GET /dashboard/applications-in-progress
GET /dashboard/upcoming-interviews
GET /dashboard/follow-ups-todo
```

---

## Example API Usage With curl

The following examples are written for Git Bash.

### 1. Create a Company

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\"}"
```

---

### 2. Create a Job Offer

```bash
curl -i -X POST http://localhost:8080/job-offers \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Java Backend Developer\",\"description\":\"Build REST APIs with Spring Boot\",\"technologies\":\"Java, Spring Boot, Hibernate, H2\",\"salary\":45000,\"companyId\":1}"
```

---

### 3. Create an Application

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENVOYEE\",\"notes\":\"Application sent\",\"jobOfferId\":1}"
```

---

### 4. Update Application Status

```bash
curl -i -X PATCH http://localhost:8080/applications/1/status \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"ENTRETIEN_RH\"}"
```

---

### 5. Create an Interview

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-10T10:30:00\",\"type\":\"RH\",\"notes\":\"HR interview\",\"jobApplicationId\":1}"
```

---

### 6. Create a Follow-up

```bash
curl -i -X POST http://localhost:8080/follow-ups \
  -H "Content-Type: application/json" \
  -d "{\"plannedDate\":\"2026-06-08\",\"notes\":\"Follow recruiter by email\",\"jobApplicationId\":1}"
```

---

### 7. Get Follow-ups To Do

```bash
curl -i http://localhost:8080/follow-ups/todo
```

---

### 8. Get Dashboard Summary

```bash
curl -i http://localhost:8080/dashboard/summary
```

---

## Error Response Format

The API returns consistent error responses.

Example for a resource not found:

```json
{
  "timestamp": "2026-06-06T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Company not found with id: 99",
  "path": "/companies/99",
  "errors": []
}
```

Example for validation errors:

```json
{
  "timestamp": "2026-06-06T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/companies",
  "errors": [
    {
      "field": "name",
      "message": "Company name is required"
    }
  ]
}
```

Example for invalid JSON, invalid enum value, or invalid date format:

```json
{
  "timestamp": "2026-06-06T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request body. Please check JSON format, enum values, and date format.",
  "path": "/applications",
  "errors": []
}
```

---

## Validation Rules

Examples of validation rules implemented in the API:

- Company name is required.
- Company website must be a valid URL.
- Job offer title is required.
- Salary must be positive or zero.
- Application status is required.
- Application date cannot be in the future.
- Interview date and time is required.
- Interview type is required.
- Follow-up planned date is required.

---

## Project Status

Implemented:

- Company module
- Job offer module
- Job application module
- Interview module
- Follow-up module
- Dashboard module
- Global exception handling
- Swagger/OpenAPI documentation
- H2 database configuration
- Unit and controller tests

---

## Future Improvements

Possible next improvements:

- Add authentication with Spring Security and JWT
- Add user accounts and ownership of applications
- Add PostgreSQL profile
- Add Docker and Docker Compose
- Add integration tests with H2
- Add pagination and sorting
- Add search/filter endpoints
- Add email reminders for follow-ups
- Build a frontend interface
- Deploy the API online

---

## Author

Project developed by Aymane as a backend portfolio project using Java and Spring Boot.
