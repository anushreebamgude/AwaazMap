<<<<<<< HEAD
# AwaazMap — Spring Boot + Maven + MySQL

This project is a Java 21 / Spring Boot 3.5.6 starter with a Thymeleaf frontend and MySQL persistence for user registration/login.

## Included in this frontend handoff
- Public homepage, login and registration screens (registration fields: full name, email, Indian mobile number and password).
- Responsive user dashboard with six modules.
- Dedicated module pages and sub-module navigation for Women Safety, Healthcare, Explore Map, Community & Awaaz, Agriculture and AI Crop Scanner.
- Individual sub-module landing pages, complaint/report form UI, shared navigation/footer and light blue / white / soft lavender theme.
- Registration maps the user's name into both `name` and `full_name` for compatibility with the existing users table, and stores the phone number in `phone`.

## Important implementation boundary
The module pages are frontend navigation/workspace shells. SOS delivery, trusted-contact messaging, GPS tracking, map data, police/hospital live search, report persistence, image upload storage, AI crop analysis, community posting, admin workflows and external weather services are NOT implemented as live services in this frontend handoff. They require backend APIs, database models, credentials, privacy controls and integration testing by the responsible team members. The report form explicitly identifies its prototype-only submission behavior.

## Setup
1. Use JDK 21, Maven, MySQL Server and MySQL Workbench.
2. Create `awaazmap_db` using `database/create_database.sql` if it does not exist.
3. In `src/main/resources/application.properties`, set your local MySQL username/password. Do not share credentials.
4. Open the folder containing `pom.xml` and run `mvn spring-boot:run` (or your installed Maven `mvn.cmd` full path in PowerShell).
5. Visit `http://localhost:8080`.

Existing database compatibility: the `users` table shown in the supplied schema contains `name`, `full_name`, `email`, `password`, `phone`, `role`, and `created_at`. The entity maps both name fields and writes the same full name to both columns. `full_name` may remain nullable as configured in the user's database.

## Ownership
Isha: common frontend UI, public pages, login/register UI, dashboard, module/sub-module navigation, report form UI and responsive styling. Riya: backend APIs/auth/report persistence integration. Akshata: database and mapping plus Women Safety/Healthcare feature implementation. Anushree: AI/ML analysis and duplicate detection.
=======
# AwaazMap
AI-Powered Community Problem Reporting and Agriculture Support Platform
>>>>>>> c289c8e311e2851985f710fd2c358ccb1d0a054c
# AwaazMap — AI-Powered Community Problem Reporting and Agriculture Support Platform

## Technology Stack
- Java 21
- Spring Boot 3.5.6
- Maven
- MySQL
- Thymeleaf
- HTML, CSS and JavaScript
- Python
- ONNX AI Model

## Project Overview
AwaazMap is a platform designed to help communities report local problems and access agriculture-related support through technology and AI.

## Main Features
- User registration and login.
- Responsive user dashboard.
- Community & Awaaz.
- Agriculture information and support.
- AI Crop Scanner.
- Women Safety.
- Healthcare.
- Explore Map.
- Weather updates.

## Project Structure
- `src/` — Java backend and frontend templates.
- `ai-crop-service/` — Python AI crop service.
- `models/` — AI model files.
- `database/` — Database creation script.
- `pom.xml` — Maven configuration.

## Setup Requirements
1. Install JDK 21.
2. Install Maven.
3. Install MySQL Server and MySQL Workbench.
4. Create the database using `database/create_database.sql`.
5. Configure your database username and the `DB_PASSWORD` environment variable.
6. Open the project folder containing `pom.xml`.
7. Run `mvn spring-boot:run`.
8. Visit `http://localhost:8080`.

## Important Note
Some features require further backend API integration, database configuration, external services and testing.

## Team Contributions
- Isha — Frontend development.
- Riya — Backend development.
- Akshata — Database and feature implementation.
- Anushree — AI/ML development.