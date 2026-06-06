# Job Tracker API - curl Examples

This document contains ready-to-use `curl` commands for testing the Job Tracker API with Git Bash, and also explains how to access the Swagger UI and the H2 console.

The API must be running before executing these commands:

```bash
mvn spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

Important: the examples use IDs like `1`, `2`, etc. If your database already contains data, replace the IDs with the values returned by your API.

---

## 1. Companies

### Create a company

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\"}"
```

### Get all companies

```bash
curl -i http://localhost:8080/companies
```

### Get company by id

```bash
curl -i http://localhost:8080/companies/1
```

### Update company

```bash
curl -i -X PUT http://localhost:8080/companies/1 \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini Maroc\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\"}"
```

### Delete company

```bash
curl -i -X DELETE http://localhost:8080/companies/1
```

### Test company not found

```bash
curl -i http://localhost:8080/companies/999
```

### Test invalid company id

```bash
curl -i http://localhost:8080/companies/abc
```

### Test company validation error

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\"}"
```

### Test invalid website

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini\",\"city\":\"Casablanca\",\"website\":\"invalid-website\"}"
```

---

## 2. Job Offers

Before creating a job offer, create a company first.

### Create a company for job offers

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\"}"
```

### Create a job offer

```bash
curl -i -X POST http://localhost:8080/job-offers \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Java Backend Developer\",\"description\":\"Build REST APIs with Spring Boot\",\"technologies\":\"Java, Spring Boot, Hibernate, H2\",\"salary\":45000,\"companyId\":1}"
```

### Get all job offers

```bash
curl -i http://localhost:8080/job-offers
```

### Get job offer by id

```bash
curl -i http://localhost:8080/job-offers/1
```

### Get job offers by company

```bash
curl -i http://localhost:8080/job-offers/company/1
```

### Update job offer

```bash
curl -i -X PUT http://localhost:8080/job-offers/1 \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Java Backend Developer Updated\",\"description\":\"Build REST APIs and microservices\",\"technologies\":\"Java, Spring Boot, Docker\",\"salary\":55000,\"companyId\":1}"
```

### Delete job offer

```bash
curl -i -X DELETE http://localhost:8080/job-offers/1
```

### Test job offer not found

```bash
curl -i http://localhost:8080/job-offers/999
```

### Test company not found when creating job offer

```bash
curl -i -X POST http://localhost:8080/job-offers \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Java Backend Developer\",\"description\":\"Build REST APIs\",\"technologies\":\"Java, Spring Boot\",\"salary\":45000,\"companyId\":999}"
```

### Test blank title

```bash
curl -i -X POST http://localhost:8080/job-offers \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"\",\"description\":\"Build REST APIs\",\"technologies\":\"Java, Spring Boot\",\"salary\":45000,\"companyId\":1}"
```

### Test negative salary

```bash
curl -i -X POST http://localhost:8080/job-offers \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Java Backend Developer\",\"description\":\"Build REST APIs\",\"technologies\":\"Java, Spring Boot\",\"salary\":-1000,\"companyId\":1}"
```

---

## 3. Applications

Before creating an application, create a company and a job offer first.

### Create application

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENVOYEE\",\"notes\":\"Application sent\",\"jobOfferId\":1}"
```

### Create application without date

The API should use the current date automatically.

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"ENVOYEE\",\"notes\":\"Application sent today\",\"jobOfferId\":1}"
```

### Get all applications

```bash
curl -i http://localhost:8080/applications
```

### Get application by id

```bash
curl -i http://localhost:8080/applications/1
```

### Get applications by status

```bash
curl -i http://localhost:8080/applications/status/ENVOYEE
```

### Update application

```bash
curl -i -X PUT http://localhost:8080/applications/1 \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENTRETIEN_RH\",\"notes\":\"HR interview planned\",\"jobOfferId\":1}"
```

### Update only application status

```bash
curl -i -X PATCH http://localhost:8080/applications/1/status \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"ENTRETIEN_TECH\"}"
```

### Move application to rejected

```bash
curl -i -X PATCH http://localhost:8080/applications/1/status \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"REFUSEE\"}"
```

### Move application to accepted

```bash
curl -i -X PATCH http://localhost:8080/applications/1/status \
  -H "Content-Type: application/json" \
  -d "{\"status\":\"ACCEPTEE\"}"
```

### Delete application

```bash
curl -i -X DELETE http://localhost:8080/applications/1
```

### Test application not found

```bash
curl -i http://localhost:8080/applications/999
```

### Test job offer not found when creating application

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENVOYEE\",\"notes\":\"Unknown offer\",\"jobOfferId\":999}"
```

### Test missing status

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"notes\":\"Missing status\",\"jobOfferId\":1}"
```

### Test future date

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2999-01-01\",\"status\":\"ENVOYEE\",\"notes\":\"Future date\",\"jobOfferId\":1}"
```

### Test invalid enum value

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENVOYE\",\"notes\":\"Invalid enum\",\"jobOfferId\":1}"
```

---

## 4. Interviews

Before creating an interview, create a company, a job offer and an application first.

### Create RH interview

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-10T10:30:00\",\"type\":\"RH\",\"notes\":\"HR interview\",\"jobApplicationId\":1}"
```

### Create technical interview

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-12T14:00:00\",\"type\":\"TECHNIQUE\",\"notes\":\"Technical interview\",\"jobApplicationId\":1}"
```

### Get all interviews

```bash
curl -i http://localhost:8080/interviews
```

### Get interview by id

```bash
curl -i http://localhost:8080/interviews/1
```

### Get interviews by application

```bash
curl -i http://localhost:8080/interviews/application/1
```

### Update interview

```bash
curl -i -X PUT http://localhost:8080/interviews/1 \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-11T11:00:00\",\"type\":\"MANAGER\",\"notes\":\"Manager interview\",\"jobApplicationId\":1}"
```

### Delete interview

```bash
curl -i -X DELETE http://localhost:8080/interviews/1
```

### Test interview not found

```bash
curl -i http://localhost:8080/interviews/999
```

### Test application not found when creating interview

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-10T10:30:00\",\"type\":\"RH\",\"notes\":\"Unknown application\",\"jobApplicationId\":999}"
```

### Test missing date

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"RH\",\"notes\":\"Missing date\",\"jobApplicationId\":1}"
```

### Test missing type

```bash
curl -i -X POST http://localhost:8080/interviews \
  -H "Content-Type: application/json" \
  -d "{\"interviewDateTime\":\"2026-06-10T10:30:00\",\"notes\":\"Missing type\",\"jobApplicationId\":1}"
```

---

## 5. Follow-ups

Before creating a follow-up, create a company, a job offer and an application first.

### Create a follow-up due today or already due

Replace the planned date with today's date or a past date if needed.

```bash
curl -i -X POST http://localhost:8080/follow-ups \
  -H "Content-Type: application/json" \
  -d "{\"plannedDate\":\"2026-06-05\",\"notes\":\"Follow recruiter by email\",\"jobApplicationId\":1}"
```

### Create a future follow-up

```bash
curl -i -X POST http://localhost:8080/follow-ups \
  -H "Content-Type: application/json" \
  -d "{\"plannedDate\":\"2026-06-20\",\"notes\":\"Future follow-up\",\"jobApplicationId\":1}"
```

### Get all follow-ups

```bash
curl -i http://localhost:8080/follow-ups
```

### Get follow-up by id

```bash
curl -i http://localhost:8080/follow-ups/1
```

### Get follow-ups by application

```bash
curl -i http://localhost:8080/follow-ups/application/1
```

### Get follow-ups to do

Returns follow-ups with `done = false` and `plannedDate <= today`.

```bash
curl -i http://localhost:8080/follow-ups/todo
```

### Update follow-up

```bash
curl -i -X PUT http://localhost:8080/follow-ups/1 \
  -H "Content-Type: application/json" \
  -d "{\"plannedDate\":\"2026-06-06\",\"notes\":\"Updated follow-up notes\",\"jobApplicationId\":1}"
```

### Mark follow-up as done

```bash
curl -i -X PATCH http://localhost:8080/follow-ups/1/done \
  -H "Content-Type: application/json" \
  -d "{\"done\":true}"
```

### Mark follow-up as not done

```bash
curl -i -X PATCH http://localhost:8080/follow-ups/1/done \
  -H "Content-Type: application/json" \
  -d "{\"done\":false}"
```

### Delete follow-up

```bash
curl -i -X DELETE http://localhost:8080/follow-ups/1
```

### Test follow-up not found

```bash
curl -i http://localhost:8080/follow-ups/999
```

### Test application not found when creating follow-up

```bash
curl -i -X POST http://localhost:8080/follow-ups \
  -H "Content-Type: application/json" \
  -d "{\"plannedDate\":\"2026-06-08\",\"notes\":\"Unknown application\",\"jobApplicationId\":999}"
```

### Test missing planned date

```bash
curl -i -X POST http://localhost:8080/follow-ups \
  -H "Content-Type: application/json" \
  -d "{\"notes\":\"Missing planned date\",\"jobApplicationId\":1}"
```

### Test missing done value

```bash
curl -i -X PATCH http://localhost:8080/follow-ups/1/done \
  -H "Content-Type: application/json" \
  -d "{}"
```

---

## 6. Dashboard

The dashboard endpoints return global job search statistics.

### Get summary

```bash
curl -i http://localhost:8080/dashboard/summary
```

### Get applications by status

```bash
curl -i http://localhost:8080/dashboard/applications-by-status
```

### Get applications in progress

```bash
curl -i http://localhost:8080/dashboard/applications-in-progress
```

### Get upcoming interviews

```bash
curl -i http://localhost:8080/dashboard/upcoming-interviews
```

### Get follow-ups to do

```bash
curl -i http://localhost:8080/dashboard/follow-ups-todo
```

---

## 7. Global Error Handling Tests

### Invalid id type

```bash
curl -i http://localhost:8080/companies/abc
```

### Malformed JSON

```bash
curl -i -X POST http://localhost:8080/companies \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Capgemini\",\"city\":\"Casablanca\",\"website\":\"https://www.capgemini.com\""
```

### Invalid enum value

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"2026-06-01\",\"status\":\"ENVOYE\",\"notes\":\"Invalid enum\",\"jobOfferId\":1}"
```

### Invalid date format

```bash
curl -i -X POST http://localhost:8080/applications \
  -H "Content-Type: application/json" \
  -d "{\"applicationDate\":\"06/01/2026\",\"status\":\"ENVOYEE\",\"notes\":\"Invalid date format\",\"jobOfferId\":1}"
```

---

## 8. Swagger and H2

### OpenAPI JSON

```bash
curl -i http://localhost:8080/v3/api-docs
```

### Swagger UI

Open in your browser:

```text
http://localhost:8080/swagger-ui.html
```

### H2 Console

Open in your browser:

```text
http://localhost:8080/h2-console
```

Connection details:

```text
JDBC URL: jdbc:h2:mem:jobtrackerdb
User: sa
Password:
```
