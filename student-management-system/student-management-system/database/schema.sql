CREATE DATABASE IF NOT EXISTS student_management;
USE student_management;

-- Spring Data JPA creates/updates the tables from the entity classes
-- because spring.jpa.hibernate.ddl-auto=update is enabled.
-- Expected relationship:
-- courses(id PK, name UNIQUE, department, course_code)
-- students(id PK, name, email UNIQUE, phone, department, date_of_birth,
--          course_id FK -> courses.id)
