# 🎓 Student Complaint Tracking System

A full-featured Java Swing + MySQL desktop application for managing student complaints at a university.

---

## 📋 Features

### Student Portal
- Register a new account / Login securely
- Submit complaints with category, priority, title, and description
- Track complaint status in real-time (Pending → In Progress → Resolved)
- View full complaint history with filters
- Reply to admin responses
- Update personal profile

### Admin Console
- Secure admin login
- Dashboard with statistics overview (total, pending, in-progress, resolved)
- View and manage ALL student complaints
- Filter complaints by status, priority, or search text
- Update complaint status (Pending / In Progress / Resolved / Rejected / Closed)
- Assign complaints to staff members
- Add public responses or internal notes (not visible to students)
- Update complaint priority
- View all registered students
- View complaint categories
- Reports & statistics screen with quick-action filters
- Full audit trail

---

## 🛠 Technology Stack

| Layer       | Technology                    |
|-------------|-------------------------------|
| Language    | Java 11+                      |
| GUI         | Java Swing (custom themed)    |
| Database    | MySQL 8.x                     |
| DB Driver   | MySQL Connector/J 8.x         |
| Pattern     | DAO (Data Access Object)      |
| Architecture| MVC (Model-View-Controller)   |

---

## 📁 Project Structure

```
StudentComplaintSystem/
├── src/
│   └── com/complaint/
│       ├── Main.java                    # Application entry point
│       ├── db/
│       │   └── DatabaseConnection.java  # Singleton DB connection
│       ├── model/
│       │   ├── User.java               # User model (Admin/Student)
│       │   ├── Complaint.java          # Complaint model
│       │   ├── Category.java           # Category model
│       │   └── ComplaintResponse.java  # Response/comment model
│       ├── dao/
│       │   ├── UserDAO.java            # User DB operations
│       │   └── ComplaintDAO.java       # Complaint DB operations
│       └── ui/
│           ├── UITheme.java            # Design system & reusable components
│           ├── LoginFrame.java         # Login & Registration screen
│           ├── StudentDashboard.java   # Student portal
│           └── AdminDashboard.java     # Admin console
├── lib/
│   └── mysql-connector-j-8.x.x.jar    # [YOU MUST ADD THIS]
├── database.sql                        # Database schema + seed data
├── build.sh                            # Linux/Mac build script
├── manifest.mf                         # JAR manifest
└── README.md
```

---

## ⚙️ Setup Instructions

### Step 1: Prerequisites
- Java JDK 11 or higher
- MySQL 8.x server running
- MySQL Connector/J (JDBC driver)

### Step 2: Download MySQL JDBC Driver
Download from: https://dev.mysql.com/downloads/connector/j/
Select "Platform Independent" → Download the ZIP
Extract and place `mysql-connector-j-8.x.xx.jar` in the `lib/` folder.

### Step 3: Configure Database
1. Open MySQL command line or MySQL Workbench
2. Run the database script:
   ```sql
   source /path/to/StudentComplaintSystem/database.sql
   ```

### Step 4: Configure DB Connection
Edit `src/com/complaint/db/DatabaseConnection.java`:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/student_complaint_db";
private static final String USER     = "root";        // your MySQL username
private static final String PASSWORD = "yourpassword"; // your MySQL password
```

### Step 5: Compile & Run

**On Linux/Mac:**
```bash
chmod +x build.sh
./build.sh
java -cp 'lib/*:StudentComplaintSystem.jar' com.complaint.Main
```

**On Windows (Command Prompt):**
```cmd
mkdir out
javac -cp "lib\*" -d out src\com\complaint\db\*.java src\com\complaint\model\*.java src\com\complaint\dao\*.java src\com\complaint\ui\*.java src\com\complaint\Main.java
java -cp "lib\*;out" com.complaint.Main
```

**Using an IDE (IntelliJ IDEA / Eclipse):**
1. Open the project
2. Add `mysql-connector-j-8.x.xx.jar` to project libraries
3. Run `com.complaint.Main`

---

## 🔐 Default Login Credentials

| Role    | Username   | Password    |
|---------|------------|-------------|
| Admin   | admin      | admin123    |
| Student | john.doe   | student123  |
| Student | jane.smith | student123  |

---

## 🗄 Database Schema

| Table                | Description                        |
|---------------------|------------------------------------|
| users               | Students and admin accounts        |
| categories          | Complaint categories               |
| complaints          | All submitted complaints           |
| complaint_responses | Replies and comments per complaint |
| audit_log           | Status change history              |

---

## 📸 Application Screens

1. **Login / Register** — Secure authentication with tabbed interface
2. **Student Dashboard** — Stats overview + recent complaints
3. **Submit Complaint** — Form with category, priority, title, description
4. **My Complaints** — Table view with "View Details" button
5. **Complaint Detail** — Full view with response thread
6. **Admin Dashboard** — Full stats panel + recent complaints table
7. **All Complaints** — Filterable list with status/priority/search
8. **Complaint Manager** — Full complaint management dialog
9. **Students** — All registered students
10. **Reports** — Statistics with quick-action links

---

## 📝 Complaint Lifecycle

```
Student Submits → PENDING
Admin Reviews   → IN_PROGRESS (with assignment)
Resolution      → RESOLVED / REJECTED
Archive         → CLOSED
```

---

## 🔧 Customization

- **Add new categories**: Insert into `categories` table in MySQL
- **Add admin users**: Insert into `users` with `role='ADMIN'`
- **Change colors**: Edit `UITheme.java` color constants
- **Change DB settings**: Edit `DatabaseConnection.java`
