# RepairFlow 🛠️

**A Home Services Marketplace Connecting Customers with Skilled Professionals**

RepairFlow is a web-based platform designed to connect customers with local service professionals such as plumbers, electricians, painters, and other skilled workers.

Customers can discover professionals, explore their services, and book services through a simple interface. Workers can manage their profiles, offerings, availability, and bookings.

## 🚀 Features

### Customer
- User registration and login
- Browse and search service professionals
- View worker profiles and available services
- Book services
- Track booking status
- Customer dashboard

### Worker
- Worker registration and login
- Manage worker profile
- Manage service offerings
- Manage availability
- View and manage customer bookings
- Accept or reject booking requests
- Update booking progress
- Worker dashboard

### Platform
- Role-based user management
- RESTful APIs
- JWT-based authentication
- MySQL database integration
- Responsive frontend

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Backend framework |
| Spring Data JPA | Database operations |
| Spring Security | Application security |
| JWT | Authentication |
| MySQL | Database |
| HTML | Frontend structure |
| CSS | Styling |
| JavaScript | Frontend functionality |
| Maven | Dependency management |
| Git & GitHub | Version control |

## 📂 Project Structure

```text
RepairFlow/
├── src/
│   ├── main/
│   │   ├── java/com/repairflow/repairflow/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           ├── css/
│   │           ├── img/
│   │           └── js/
│   └── test/
├── pom.xml
├── mvnw
└── README.md
```

## ⚙️ Getting Started

### Prerequisites
- Java 21
- MySQL 8+
- Git

### 1. Clone the repository

```bash
git clone https://github.com/thakresarthak2006-lgtm/RepairFlow.git
```

### 2. Open the project

```bash
cd RepairFlow
```

### 3. Create MySQL database

```sql
CREATE DATABASE repairflow_db;
```

### 4. Configure environment variables

Set the following environment variables before running the application:

```text
DB_URL=jdbc:mysql://localhost:3306/repairflow_db
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_new_secure_secret
```

Do not commit actual passwords or secret keys to GitHub.

### 5. Run the application

On Windows:

```bash
.\mvnw.cmd spring-boot:run
```

### 6. Open in browser

```text
http://localhost:8080
```

## 🔐 Security

- JWT-based authentication
- Password hashing
- Role-based authorization
- Environment-based configuration for sensitive credentials

## 👨‍💻 Developer

**Sarthak Thakre**

- GitHub: https://github.com/thakresarthak2006-lgtm
- LinkedIn: https://www.linkedin.com/in/sarthak-thakre-devdose-daddu

---

⭐ If you find this project interesting, consider giving it a star!