# DevConnect - Postman test cases (Group B)

Use these in Postman **or** import `docs/postman/DevConnect-GroupB.postman_collection.json` (same cases, with automatic assertions).

## Before you start

1. App running on `http://localhost:8080` (`.\mvnw spring-boot:run`).
2. Skills seeded once: run `docs/sql/seed_skills.sql` in pgAdmin (gives skill ids 1-6: Java, Spring Boot, PostgreSQL, React, Python, Docker).
3. For a clean run (ids start at 1 again), run this in pgAdmin Query Tool (skills are kept):
   ```sql
   TRUNCATE project_members, projects, developer_skills, developers RESTART IDENTITY CASCADE;
   ```
4. For POST / PUT / PATCH set **Body -> raw -> JSON** (Postman adds `Content-Type: application/json`).
5. IDs below assume a clean database and the order given (developers 1 and 2, projects 1, 2, 3). Otherwise use the ids returned by the create calls.


## Developer module

### 00 Health

`GET http://localhost:8080/health`

**Expected status: 200**

### 01 Create developer 1 (201)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "name": "Aryan Sharma",
  "email": "aryan@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend developer",
  "yearsOfExperience": 2.5,
  "city": "Bengaluru",
  "githubUrl": "aryan-dev",
  "linkedinUrl": "linkedin.com/in/aryan-dev",
  "skillIds": [
    1,
    2
  ]
}
```

**Expected status: 201**  
Also check: has id + createdAt, 2 skills; no recursive fields

### 02 Create developer 2 (201)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "name": "Riya Verma",
  "email": "riya@example.com",
  "phoneNumber": "9123456780",
  "bio": "Full stack developer",
  "yearsOfExperience": 4,
  "city": "Pune",
  "githubUrl": "riya-codes",
  "linkedinUrl": "linkedin.com/in/riya-codes",
  "skillIds": [
    2,
    3
  ]
}
```

**Expected status: 201**

### 03 Create duplicate email (409)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "name": "Aryan Sharma",
  "email": "aryan@example.com",
  "phoneNumber": "9000000001",
  "bio": "Backend developer",
  "yearsOfExperience": 2.5,
  "city": "Bengaluru",
  "githubUrl": "other-gh",
  "linkedinUrl": "other-li",
  "skillIds": [
    1,
    2
  ]
}
```

**Expected status: 409**

### 04 Create duplicate phone (409)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "name": "Aryan Sharma",
  "email": "new@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend developer",
  "yearsOfExperience": 2.5,
  "city": "Bengaluru",
  "githubUrl": "other-gh2",
  "linkedinUrl": "other-li2",
  "skillIds": [
    1,
    2
  ]
}
```

**Expected status: 409**

### 05 Create invalid - missing name (400)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "email": "aryan@example.com",
  "phoneNumber": "9876543210",
  "bio": "Backend developer",
  "yearsOfExperience": 2.5,
  "city": "Bengaluru",
  "githubUrl": "aryan-dev",
  "linkedinUrl": "linkedin.com/in/aryan-dev",
  "skillIds": [
    1,
    2
  ]
}
```

**Expected status: 400**

### 06 Create with unknown skill id (404)

`POST http://localhost:8080/api/v1/developers`

Body (raw JSON):

```json
{
  "name": "Aryan Sharma",
  "email": "x@example.com",
  "phoneNumber": "9000000002",
  "bio": "Backend developer",
  "yearsOfExperience": 2.5,
  "city": "Bengaluru",
  "githubUrl": "x-gh",
  "linkedinUrl": "x-li",
  "skillIds": [
    9999
  ]
}
```

**Expected status: 404**

### 07 List all (200)

`GET http://localhost:8080/api/v1/developers`

**Expected status: 200**  
Also check: array with >=2

### 08 Get by id (200)

`GET http://localhost:8080/api/v1/developers/1`

**Expected status: 200**  
Also check: right developer

### 09 Get unknown id (404)

`GET http://localhost:8080/api/v1/developers/99999`

**Expected status: 404**

### 10 Search skill=java (match, case-insensitive)

`GET http://localhost:8080/api/v1/developers/search?skill=java`

**Expected status: 200**  
Also check: at least 1, no duplicates

### 11 Search skill=Spring Boot (2 developers, each once)

`GET http://localhost:8080/api/v1/developers/search?skill=Spring Boot`

**Expected status: 200**  
Also check: 2 results

### 12 Search skill=Rust (no match -> 200 [])

`GET http://localhost:8080/api/v1/developers/search?skill=Rust`

**Expected status: 200**  
Also check: empty array

### 13 PUT full update (200)

`PUT http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "name": "Aryan S. Sharma",
  "email": "aryan@example.com",
  "phoneNumber": "9876543210",
  "bio": "Senior backend developer",
  "yearsOfExperience": 3,
  "city": "Mumbai",
  "githubUrl": "aryan-dev",
  "skillIds": [
    1,
    3
  ]
}
```

**Expected status: 200**  
Also check: replaced; omitted linkedinUrl cleared; skills replaced with 2

### 14 PUT with email of another developer (409)

`PUT http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "name": "Aryan S. Sharma",
  "email": "riya@example.com",
  "phoneNumber": "9876543210",
  "bio": "x bio",
  "yearsOfExperience": 3
}
```

**Expected status: 409**

### 15 PUT unknown id (404)

`PUT http://localhost:8080/api/v1/developers/99999`

Body (raw JSON):

```json
{
  "name": "Nobody",
  "email": "nobody@example.com",
  "phoneNumber": "9555555555",
  "bio": "x bio",
  "yearsOfExperience": 1
}
```

**Expected status: 404**

### 16 PATCH only city (others unchanged)

`PATCH http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "city": "Delhi"
}
```

**Expected status: 200**  
Also check: city changed; others unchanged

### 17 PATCH explicit null (treated as unchanged)

`PATCH http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "city": null,
  "bio": null
}
```

**Expected status: 200**  
Also check: city still Delhi

### 18 PATCH empty string clears optional field

`PATCH http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "city": ""
}
```

**Expected status: -**  
Also check: city cleared

### 19 PATCH skillIds [] removes all skills

`PATCH http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "skillIds": []
}
```

**Expected status: -**  
Also check: no skills

### 20 PATCH duplicate email (409)

`PATCH http://localhost:8080/api/v1/developers/1`

Body (raw JSON):

```json
{
  "email": "riya@example.com"
}
```

**Expected status: 409**

### 21 PATCH unknown id (404)

`PATCH http://localhost:8080/api/v1/developers/99999`

Body (raw JSON):

```json
{
  "city": "X"
}
```

**Expected status: 404**


## Project module

### P01 Create project 1 (201)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "DevConnect Mobile App",
  "description": "Cross-platform app for the DevConnect community",
  "ownerId": 1
}
```

**Expected status: 201**  
Also check: status defaults OPEN + owner is member

### P02 Create project 2 (201)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "Open Source Dashboard",
  "description": "Analytics dashboard",
  "status": "IN_PROGRESS",
  "ownerId": 2
}
```

**Expected status: 201**

### P03 Duplicate title same owner (409)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "devconnect mobile app",
  "description": "Same title, different case",
  "ownerId": 1
}
```

**Expected status: 409**

### P04 Unknown owner (404)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "Ghost Project",
  "description": "Owner does not exist",
  "ownerId": 999999
}
```

**Expected status: 404**

### P05 Invalid - missing title (400)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "description": "No title",
  "ownerId": 1
}
```

**Expected status: 400**

### P06 Invalid status value (400)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "Bad Status",
  "description": "x",
  "status": "FINISHED",
  "ownerId": 1
}
```

**Expected status: 400**

### P07 List all (200)

`GET http://localhost:8080/api/v1/projects`

**Expected status: 200**  
Also check: array

### P08 Get by id (200)

`GET http://localhost:8080/api/v1/projects/1`

**Expected status: 200**

### P09 Get unknown id (404)

`GET http://localhost:8080/api/v1/projects/999999`

**Expected status: 404**

### P10 Search skill=java (match, case-insensitive)

`GET http://localhost:8080/api/v1/projects/search?skill=java`

**Expected status: 200**  
Also check: no duplicate projects

### P11 Search skill=Rust (no match -> 200 [])

`GET http://localhost:8080/api/v1/projects/search?skill=Rust`

**Expected status: 200**  
Also check: empty

### P12 Projects by developer (200)

`GET http://localhost:8080/api/v1/projects/developer/1`

**Expected status: 200**

### P13 Projects by unknown developer (404)

`GET http://localhost:8080/api/v1/projects/developer/999999`

**Expected status: 404**

### P14 PUT full update (200)

`PUT http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "title": "DevConnect Mobile v2",
  "description": "Rewritten description",
  "status": "IN_PROGRESS"
}
```

**Expected status: 200**  
Also check: replaced

### P15 PUT same title on own project (200, no self-conflict)

`PUT http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "title": "DevConnect Mobile v2",
  "description": "d",
  "status": "OPEN"
}
```

**Expected status: 200**

### P16 PUT missing status (400)

`PUT http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "title": "No Status",
  "description": "d"
}
```

**Expected status: 400**

### P17 PUT unknown id (404)

`PUT http://localhost:8080/api/v1/projects/999999`

Body (raw JSON):

```json
{
  "title": "Whatever",
  "description": "d",
  "status": "OPEN"
}
```

**Expected status: 404**

### P18 PATCH only status (others unchanged)

`PATCH http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "status": "COMPLETED"
}
```

**Expected status: 200**  
Also check: status changed, title kept

### P19 PATCH explicit null (treated as unchanged)

`PATCH http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "description": null
}
```

**Expected status: 200**  
Also check: description kept

### P20 PATCH blank title (400)

`PATCH http://localhost:8080/api/v1/projects/1`

Body (raw JSON):

```json
{
  "title": "   "
}
```

**Expected status: 400**

### P21a Create 2nd project for owner 1 (201)

`POST http://localhost:8080/api/v1/projects`

Body (raw JSON):

```json
{
  "title": "Second Project",
  "description": "for conflict test",
  "ownerId": 1
}
```

**Expected status: 201**

### P21b PATCH 2nd project to clash with first title (409)

`PATCH http://localhost:8080/api/v1/projects/3`

Body (raw JSON):

```json
{
  "title": "devconnect mobile v2"
}
```

**Expected status: 409**

### P22 PATCH unknown id (404)

`PATCH http://localhost:8080/api/v1/projects/999999`

Body (raw JSON):

```json
{
  "status": "OPEN"
}
```

**Expected status: 404**


## Persistence check (survives restart)

1. After the cases above, call `GET http://localhost:8080/api/v1/developers` and `GET http://localhost:8080/api/v1/projects` and note the data.
2. Stop the app (Ctrl+C in the terminal) and start it again (`.\mvnw spring-boot:run`).
3. Call both GET endpoints again - the same records must still be there (`ddl-auto=update` keeps the tables and data).

## Confirm in PostgreSQL (pgAdmin Query Tool, database `devconnectb`)

```sql
SELECT * FROM developers;
SELECT * FROM developer_skills;
SELECT * FROM projects;
SELECT * FROM project_members;   -- owner appears here with member_role = 'OWNER'
```
