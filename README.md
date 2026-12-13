# E-Commerce Backend

A RESTful e-commerce backend application developed using Java and Spring Boot. The application provides product management, user authentication, shopping cart functionality, and order processing.

## Technologies Used

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT Authentication
- Maven

## Features

### 1. Product Management
- Create products
- Retrieve all products
- Retrieve products by ID
- Update product details
- Delete products

### 2. User Authentication
- User registration
- User login
- Password encryption using BCrypt
- JWT-based authentication

### 3. Security
- Spring Security integration
- Stateless authentication
- Role-based access control
- Protected API endpoints

### 4. Shopping Cart
- Add products to cart
- View cart items
- Update cart quantities
- Remove cart items

### 5. Order Management
- Place orders
- Manage order status
- Admin order management
- Stock management during order placement

### 6. Exception Handling
- Centralized exception handling
- Validation error responses
- Custom error responses

Project Structure

```text
src/
 ├── main/
 │   ├── java/
 │   │   └── com/ecommerce/backend/
 │   │       ├── config/
 │   │       ├── controller/
 │   │       ├── dto/
 │   │       ├── entity/
 │   │       ├── exception/
 │   │       ├── repository/
 │   │       └── service/
 │   └── resources/
 └── test/
```

Database

MySQL is used for persistent data storage.

 Running the Project

1. Clone the repository.
2. Configure your MySQL database.
3. Update the database configuration in `application.properties`.
4. Configure your JWT secret securely.
5. Run the application using Maven or your IDE.

Project Status

Core backend implementation completed. API testing and final verification are in progress.

## Author

Developed as a hands-on project to strengthen backend development skills using Java and Spring Boot.
