# Smart Campus Management System (Java Swing + MySQL JDBC)

A complete modular Object-Oriented Java desktop application for managing student records, campus Lost & Found reports, peer Skill Sharing, and Emergency Alerts backed by MySQL.

---

## 1. Project Structure

```text
smart-campus-java/
├── pom.xml
├── db.properties.example
├── database/
│   └── smart_campus.sql
└── src/main/java/smartcampus/
    ├── Main.java
    ├── database/
    │   └── DatabaseConnection.java
    ├── model/
    │   ├── Person.java              (abstract base class)
    │   ├── User.java                (extends Person)
    │   ├── Student.java             (extends Person)
    │   ├── LostFoundItem.java
    │   ├── Skill.java
    │   └── EmergencyAlert.java
    ├── dao/
    │   ├── CrudDAO.java             (generic CRUD interface)
    │   ├── UserDAO.java
    │   ├── StudentDAO.java
    │   ├── LostFoundDAO.java
    │   ├── SkillDAO.java
    │   └── EmergencyAlertDAO.java
    ├── controller/
    │   ├── AuthController.java
    │   ├── StudentController.java
    │   ├── LostFoundController.java
    │   ├── SkillController.java
    │   └── EmergencyAlertController.java
    ├── util/
    │   ├── CampusException.java
    │   ├── PasswordUtil.java
    │   ├── ValidationUtil.java
    │   ├── FileExportUtil.java
    │   └── UITheme.java
    └── view/
        ├── LoginFrame.java
        ├── DashboardFrame.java
        ├── StudentPanel.java
        ├── LostFoundPanel.java
        ├── SkillSharingPanel.java
        └── EmergencyAlertPanel.java
```

---

## 2. Java OOP & Core Concepts Applied

- **Abstraction & Inheritance**: `Person` is an abstract superclass extended by both `User` and `Student`. `CrudDAO<T, ID>` abstracts standard database operations.
- **Polymorphism & Method Overriding**: `User` and `Student` override `getDisplaySummary()`; every DAO implements `CrudDAO` methods.
- **Method Overloading**: `StudentDAO.search(String keyword)` and `StudentDAO.search(String department, int year)`.
- **Encapsulation**: Private model fields exposed via validated getters/setters.
- **Constructors**: Default and parameterized constructors with `super(...)` chaining.
- **Exception Handling**: Custom checked `CampusException` + `try-with-resources` across all JDBC and file operations.
- **Collections**: `ArrayList<T>` used across DAOs, controllers, and Swing table loaders.
- **File Handling**: `FileExportUtil` exports student tables to `.csv` and appends timestamped actions to `campus_activity.log`.
- **JDBC & Security**: `PreparedStatement` prevents SQL injection; `PasswordUtil` verifies salted SHA-256 password hashes.

---

## 3. Prerequisites & Dependencies

- **JDK 17 or higher**
- **MySQL Server 8.0+** (or MariaDB)
- **Maven 3.8+** (automatically downloads `com.mysql:mysql-connector-j:8.4.0`)

*(If running without Maven, download `mysql-connector-j-8.4.0.jar` from Maven Central and add it to your project classpath.)*

---

## 4. Step-by-Step Setup Instructions

### Step 1: Create the MySQL Database
Run the SQL script included in `database/smart_campus.sql`:

```bash
mysql -u root -p < database/smart_campus.sql
```

Or open `database/smart_campus.sql` in **MySQL Workbench** and execute the entire script.

### Step 2: Configure JDBC Credentials
Copy `db.properties.example` to `db.properties` in the `smart-campus-java/` root and enter your MySQL username and password:

```properties
db.url=jdbc:mysql://localhost:3306/smart_campus?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
```

---

## 5. How to Run

### Option A: IntelliJ IDEA
1. **File -> Open** and select the `smart-campus-java` folder (`pom.xml` is detected automatically).
2. Wait for Maven to import `mysql-connector-j`.
3. Open `src/main/java/smartcampus/Main.java` and click **Run 'Main.main()'**.

### Option B: VS Code
1. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`).
2. Open the `smart-campus-java` folder in VS Code.
3. Open `src/main/java/smartcampus/Main.java` and click **Run** above `main(String[] args)`, or run in terminal:
   ```bash
   mvn compile exec:java
   ```

---

## 6. Sample Login Credentials

| Role | Username | Password | Access Level |
| --- | --- | --- | --- |
| **Admin** | `admin` | `admin123` | Full student CRUD, Lost & Found status updates, create/delete emergency alerts |
| **Student** | `student1` | `student123` | View directory, report/search Lost & Found, post/search skills, view alerts |

---

## 7. Application Workflow

1. **LoginFrame** validates credentials via `AuthController -> UserDAO -> PasswordUtil.verifyPassword()`.
2. **DashboardFrame** opens with role-based sidebar navigation and real-time MySQL KPI cards.
3. Each module panel calls its **Controller**, which validates input with `ValidationUtil`, executes parameterized SQL via its **DAO**, and logs activity with `FileExportUtil`.
4. **Logout** records the session exit in `campus_activity.log` and returns cleanly to `LoginFrame`.
