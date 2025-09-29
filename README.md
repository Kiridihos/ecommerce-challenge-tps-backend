# E-commerce Backend

This project is a Spring Boot backend for an e-commerce application. It provides RESTful APIs for managing products, orders, customers, and user authentication.

## Project Overview

*   **Backend Framework:** Spring Boot
*   **Language:** Java 21
*   **Database:** PostgreSQL
*   **Authentication:** Spring Security with JWT
*   **Data Access:** Spring Data JPA with Hibernate
*   **Build Tool:** Maven

## Prerequisites

*   Java 21
*   Maven
*   PostgreSQL database named `ecommerce`

## Configuration

1.  Open `src/main/resources/application.yml`.
2.  Update the `spring.datasource` properties with your PostgreSQL username and password.

## Running the Application

You can run the application using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

The application will start on the default port (usually 8080).

## Building the Application

To build the project into a JAR file, run:

```bash
./mvnw clean install
```

The resulting JAR file will be in the `target` directory.

## Running Tests

To run the tests, use the following command:

```bash
./mvnw test
```
