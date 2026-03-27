Enterprise Supply Chain Logistics API
-------------------------------------
A secure, full-stack logistics management system designed to track shipments through a strict operational state machine. Built with Spring Boot 3, protected by Stateless JWT Security, and visualized through a Vanilla JavaScript/CSS Dashboard.

Architecture & Tech Stack
--------------------------

* Backend: Java 17, Spring Boot 3, Spring Web
* Security: Spring Security, JSON Web Tokens (JJWT), Custom Filter Chains, CORS Configuration
* Database: MySQL, Spring Data JPA, Hibernate ORM
* Frontend: Vanilla HTML5, CSS3, ES6 JavaScript (Fetch API)

Core Features
-----------------
1.  Cryptographic Authentication: Custom-built security layer utilizing HS256-signed JSON Web Tokens.
2.  Stateless Session Management: Fully decoupled frontend and backend communication without relying on server-side cookies or sessions.
3.  Strict State Machine Logic: Enforces physical supply chain rules via business logic (`PENDING` $\rightarrow$ `PACKED` $\rightarrow$ `SHIPPED` $\rightarrow$ `DELIVERED`). Invalid transitions are mathematically blocked at the Service layer and rolled back via `@Transactional`.
4.  CORS Resiliency: Custom preflight `OPTIONS` configuration to allow secure cross-origin browser requests.

 API Endpoints
 --------------

| Method | Endpoint | Description | Security |
| `POST` | `/api/auth/login` | Authenticates user and returns JWT | Public |
| `GET` | `/api/shipments` | Retrieves all active shipments |  Bearer Token |
| `GET` | `/api/shipments/{id}` | Retrieves specific shipment details |  Bearer Token |
| `PUT` | `/api/shipments/{id}/status` | Triggers a state machine transition |  Bearer Token |

Local Setup Instructions
------------------------

Prerequisites
* Java 17+
* MySQL Server running on default port `3306`
* Maven

 1. Database Configuration
Create a local MySQL database named `logistics_db`. The Spring Boot `application.properties` is configured for `update`, meaning Hibernate will automatically generate the schema and tables upon startup.

2. Environment Setup
Clone the repository and build the backend:
```bash
git clone [https://github.com/YourUsername/SupplyChainLogistics.git](https://github.com/YourUsername/SupplyChainLogistics.git)
cd SupplyChainLogistics
mvn clean install
mvn spring-boot:run
