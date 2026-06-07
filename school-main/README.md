# School Management System

A beginner Java Spring Boot CRUD application for managing students, teachers, and principals.

## Technology stack

- Java 17
- Spring Boot 3.4.4
- Thymeleaf
- MySQL
- Maven

## Project organization

```
school-main/
  pom.xml
  README.md
  .gitignore
  school-schema.sql
  src/
    main/
      java/com/example/demo/
        StudentManagementApplication.java
        controller/
          SchoolController.java
        model/
          Student.java
          Teacher.java
          Principal.java
        repository/
          SchoolRepository.java
      resources/
        application.properties
        static/
          styles.css
          image/
        templates/
          *.html
```

## How the code is arranged

- `StudentManagementApplication.java` — application entry point
- `controller/SchoolController.java` — handles web pages, form submission, login, and routing
- `repository/SchoolRepository.java` — handles all database operations for students, teachers, and principals
- `model/*.java` — data classes for application objects
- `templates/` — Thymeleaf HTML pages
- `static/` — CSS and static assets

## How to run

1. Start MySQL and create the `school` database.
2. Run the SQL in `school-schema.sql` to create tables and seed sample data.
3. Update `src/main/resources/application.properties` with your database credentials.
4. From the project root run:

```bash
./mvnw spring-boot:run
```

5. Open `http://localhost:8081`

## Interview talking points

- The project follows a simple MVC structure:
  - Controller handles HTTP requests and selects views.
  - Repository separates database code from controller logic.
  - Model classes represent application entities.
- The app demonstrates CRUD operations with MySQL and Thymeleaf.
- It includes duplicate detection for student and teacher email entries.
- It has an admin login flow using stored hashed passwords.
- The repository layer makes business logic easier to understand and maintain.

## Notes

- The app currently uses plain JDBC for database access.
- A stronger version would add services, validation, and unit tests.
