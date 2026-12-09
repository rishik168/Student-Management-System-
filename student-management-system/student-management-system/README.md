# Student Management System

A Java full-stack Student Management System built with Spring Boot, Thymeleaf, HTML, CSS, JavaScript and MySQL.

## Features
- Dashboard with student, course and department counts
- Student create, read, update and delete (CRUD)
- Course create, read, update and delete (CRUD)
- Search students by name, email, department or course
- Validation for required fields, email, phone and date of birth
- Relational mapping: many students can belong to one course
- MySQL persistence through Spring Data JPA

## Requirements
- Java 17+
- Maven 3.8+
- MySQL 8+

## 1. Create the database
Start MySQL and execute:

```sql
CREATE DATABASE student_management;
```

You can also run `database/schema.sql` in MySQL Workbench.

## 2. Configure database credentials
Open `src/main/resources/application.properties`. The defaults are:
- URL: `jdbc:mysql://localhost:3306/student_management`
- Username: `root`
- Password: empty

Change the password to your local MySQL password, or set environment variables:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Example (PowerShell):
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

## 3. Run the application
From the project root:

```bash
mvn spring-boot:run
```

Or package and run:
```bash
mvn clean package
java -jar target/student-management-system-1.0.0.jar
```

Open http://localhost:8080

## 4. First use
1. Open Courses and add a few courses.
2. Open Students and add student records.
3. Assign a course to each student.
4. Use the search box to filter records.
5. Edit or delete records as needed.

## Database design
- `courses` is the parent table.
- `students.course_id` is a foreign key referencing `courses.id`.
- One course can have multiple students; a student can be assigned to zero or one course.
- Student email and course name are unique.

## Useful SQL practice queries
```sql
-- All students with their course names
SELECT s.id, s.name, s.email, s.department, c.name AS course
FROM students s
LEFT JOIN courses c ON c.id = s.course_id;

-- Number of students in each department
SELECT department, COUNT(*) AS total_students
FROM students
GROUP BY department
ORDER BY total_students DESC;

-- Departments having more than 2 students
SELECT department, COUNT(*) AS total_students
FROM students
GROUP BY department
HAVING COUNT(*) > 2;

-- Students without an assigned course
SELECT * FROM students WHERE course_id IS NULL;

-- Courses and their enrolled student counts
SELECT c.name, COUNT(s.id) AS enrolled_students
FROM courses c
LEFT JOIN students s ON s.course_id = c.id
GROUP BY c.id, c.name;

-- Find students whose names contain 'ri'
SELECT * FROM students WHERE name LIKE '%ri%';
```

## Troubleshooting
- **Access denied for user:** check DB_USERNAME and DB_PASSWORD.
- **Unknown database:** create `student_management` before starting the app.
- **Communications link failure:** ensure MySQL service is running and port 3306 is available.
- **Port 8080 already in use:** set `server.port=8081` in application.properties.
- **Java version issue:** run `java -version`; use Java 17 or newer.

## Notes
This is an educational project. It does not include login/role-based access control. Add Spring Security before deploying it for real institutional use.
