# Home Repair Service Management System

A desktop application for a home repair business to manage customers, technicians,
services, bookings and payments.

**Built with:** Java 17+ (Swing), MySQL 8, JDBC, Maven

![Login](docs/login.png)
![Dashboard](docs/dashboard.png)
![Bookings](docs/bookings.png)

## 1. Features
| Module | What it does |
|---|---|
| Login | Username and password; passwords stored as salted hashes |
| Dashboard | Totals, open bookings, money received and pending |
| Customers | Add, update, delete, search |
| Technicians | Skill and availability |
| Services | Repair types and base price |
| Bookings | Customer + service + technician, date, status, amount, payment |
| Account | Change password; admin creates staff logins |

Roles: **ADMIN** can do everything. **STAFF** cannot delete or create logins.

## 2. Install the software (one time)
1. **JDK 17 or newer**: https://adoptium.net
2. **MySQL Server 8** and **MySQL Workbench**: https://dev.mysql.com/downloads/ (remember the root password you set)
3. **IntelliJ IDEA** (Maven is built in): https://www.jetbrains.com/idea/
4. **Git**: https://git-scm.com/downloads

## 3. Create the database
1. Open MySQL Workbench and connect as `root`.
2. File > Open SQL Script > `database/schema.sql`, then click the lightning button.
3. Optional demo records: run `database/sample_data.sql` the same way (only once).

## 4. Configure
Copy `db.properties.example`, name the copy `db.properties` (same folder), and put your
MySQL password in it. This file is in `.gitignore`, so your password is not uploaded.

## 5. Run
**IntelliJ:** File > Open > select this folder > wait for Maven to download >
open `src/main/java/com/homerepair/Main.java` > click the green Run arrow.

**Terminal** (only if Maven is installed), from this folder:

    mvn compile exec:java

First login: **admin** / **admin123**. Change it in the Account tab.

## 6. How to use it (demo order)
1. Log in.
2. **Services**: add the repair types.
3. **Technicians**: add workers.
4. **Customers**: add the customer (phone = 10 digits).
5. **Bookings**: choose customer, service, date (YYYY-MM-DD), amount; click Add.
6. Click that booking, choose a technician, set status `Assigned`, click Update.
7. After the work: status `Completed`, payment `Paid`, Update.
8. **Dashboard**: see the totals change.

To edit any record, click its row, change the boxes and press Update.
Technician availability is changed by hand in the Technicians tab.

## 7. Database design

    customers (1) ----< (many) bookings (many) >---- (1) services
    technicians (1) --< (many) bookings
    users  (login only)

| Table | Primary key | Important columns |
|---|---|---|
| users | user_id | username, password_hash, role |
| customers | customer_id | name, phone, email, address |
| technicians | technician_id | name, phone, skill, availability |
| services | service_id | service_name, category, base_price |
| bookings | booking_id | customer_id, service_id, technician_id, visit_date, status, amount, payment_status |

## 8. How the code works
All files are in `src/main/java/com/homerepair/`.

| File | Job |
|---|---|
| Main.java | Starts the program |
| Database.java | Connects to MySQL and runs SQL |
| PasswordUtil.java | Hashes and checks passwords |
| UserDao.java | Login and user records |
| LoginFrame.java | Login window |
| MainFrame.java | Main window; lists the fields of each tab |
| Field.java | Describes one input box |
| CrudPanel.java | Reusable form + table used by four tabs |
| DashboardPanel.java | Totals |
| AccountPanel.java | Passwords and staff logins |
| Ui.java | Friendly error messages |

Flow when you press **Add**: the form is checked, an `INSERT` is built, `Database` sends it
to MySQL, and the table is reloaded.

## 9. How the project was built (for your report)
1. **Requirements:** list what the business stores and does.
2. **Database design:** choose tables and relationships (section 7); write `schema.sql`.
3. **Project setup:** Maven project with the MySQL driver in `pom.xml`.
4. **Connection:** `Database.java` and `db.properties`.
5. **Login:** `PasswordUtil`, `UserDao`, `LoginFrame`.
6. **Modules:** `CrudPanel`, then the field lists in `MainFrame`.
7. **Dashboard:** summary queries.
8. **Testing:**

| Test | Expected result |
|---|---|
| Wrong password | Login refused |
| Phone with 3 digits | Error message, nothing saved |
| Same phone twice | "Already exists" message |
| Delete a customer who has a booking | Refused |
| Log in as staff | No Delete button |

**Future scope:** bill printing, reports by date, customer self-booking website, SMS alerts.

## 10. Put it on GitHub
1. Create an account at https://github.com.
2. Click **+ > New repository**, name it `home-repair-service-management`.
   Do **not** tick "Add a README". Click **Create repository**.
3. Open a terminal inside the project folder and run (replace YOUR-USERNAME):

        git config --global user.name "Your Name"
        git config --global user.email "you@example.com"
        git init
        git add .
        git status
        git commit -m "Home Repair Service Management system"
        git branch -M main
        git remote add origin https://github.com/YOUR-USERNAME/home-repair-service-management.git
        git push -u origin main

4. In `git status`, check that `db.properties` is **not** listed.
5. Sign in when the browser window opens. Refresh the GitHub page to see your project.

Later changes: `git add .`, then `git commit -m "what changed"`, then `git push`.

## 11. Common problems
| Message | Fix |
|---|---|
| Access denied for user | Wrong password in `db.properties` |
| Communications link failure | MySQL service is not running |
| Unknown database | Run `schema.sql` |
| db.properties not found | Put it beside `pom.xml` and run from that folder |
| Public Key Retrieval is not allowed | Add `?allowPublicKeyRetrieval=true&useSSL=false` to `db.url` (local use only) |
| `git` or `mvn` not recognised | Install it and reopen the terminal; for Maven, use IntelliJ instead |
