# Library API

## Overview
Library API is a REST service for managing people (`Employee`, `Student`, `Retiree`) and their positions.  
Features include:  
- Create, edit, and search people  
- Assign positions to employees  
- CSV import with Redis queue  
- Data validation and optimistic locking  
- Account security with login attempt tracking  
- **Easily extensible:** new person types can be added without modifying existing code

**Technologies:** Java 17, Spring Boot 3, Spring Data JPA, Spring Security, Redis, H2, Liquibase

---

## Extensibility

The project is designed to be easily extensible. You can add new types of people by implementing a new `PersonFacade` and defining its specific fields, DTOs, views, and import logic. Existing code does not need to be modified.

---

## Models

### Person (abstract)
- `id`, `type`, `firstName`, `lastName`, `pesel`  
- `birthdate`, `gender`, `height`, `weight`, `email`  
- `version` (optimistic locking)  

### Employee
- `employmentStartDate`, `currentPosition`, `salary`, `positions`  

### Student
- `universityName`, `yearOfStudy`, `fieldOfStudy`, `scholarship`  

### Retiree
- `pension`, `yearsWorked`  

### Position
- `position`, `salary`, `fromDate`, `toDate`  
- Linked to an `Employee`

---

## API Endpoints

### People
- **POST** `/api/v1/people` – create a person  
- **PUT** `/api/v1/people/{id}` – edit a person  
- **POST** `/api/v1/people/_search` – search with criteria (paginated)

**Example JSON (CreatePersonCommand):**
```json
{
  "classType": "employee",
  "parameters": [
    {"key": "firstName", "value": "John"},
    {"key": "lastName", "value": "Doe"},
    {"key": "pesel", "value": "90010112345"},
    {"key": "height", "value": "180
