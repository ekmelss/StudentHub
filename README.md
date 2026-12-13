<div align="center">

<img src="src/main/webapp/assets/logo.png" alt="StudentHub logo" width="200">

# StudentHub

**Food delivery, runners and rides for UiTM Tapah students, in one campus app.**

![Java](https://img.shields.io/badge/Java-21%2B-ED8B00?logo=openjdk&logoColor=white)
![Jakarta EE](https://img.shields.io/badge/Jakarta_Servlet-6.1-1F6FEB)
![Tomcat](https://img.shields.io/badge/Tomcat-11-F8DC75?logo=apachetomcat&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Tests](https://img.shields.io/badge/JUnit_5-93_passing-25A162?logo=junit5&logoColor=white)

[Features](#features) · [Screenshots](#screenshots) · [Quick start](#quick-start) · [Tech](#tech-stack) · [Tests](#tests)

<img src="docs/shots/03-food.png" alt="StudentHub food marketplace with the 3D campus map" width="900">

</div>

## Why StudentHub

Students at UiTM Tapah order food, find runners and look for rides through scattered WhatsApp and Telegram groups: no tracking, no fixed fees and no way to know who is safe. Small food sellers cannot afford the 15% to 25% commission of big delivery apps.

StudentHub puts all of it in one place, for students only:

- 🍛 **Order food** from campus stalls and Tapah shops, for pickup or delivery to your hostel block.
- 🛵 **Earn as a runner** by delivering orders between classes.
- 🚗 **Find a driver** for trips to town, the bus station or KTM.
- 🧼 **Eat safely** with HubSafe hygiene scores and food safety reports.

## Features

| | Role | Highlights |
|---|---|---|
| 🎓 | **Student** | Search and filter stalls · cart and checkout · discount codes · FPX payment · live order tracking · ratings · driver directory |
| 🛵 | **Runner** | Delivery job board · up to 2 jobs at a time · 4-digit delivery code · hygiene spot checks · earnings for 7, 14 or 21 days |
| 🚗 | **Driver** | Listing with vehicle and rates · 7-day, 30-day or semester plans · Available / Unavailable switch |
| 🏪 | **Vendor** | Storefront and menu · kanban order board · sold-out switch · sales dashboard with CSV export |
| 🛡️ | **Admin** | Document verification · report handling · account actions · platform statistics · refunds · discount codes |

One account, many roles: an approved student switches between Customer, Runner and Driver pages without registering again.

## Screenshots

<table>
  <tr>
    <td><img src="docs/shots/04-stall-cart.png" alt="Stall menu and cart"><p align="center"><b>Stall menu and cart</b></p></td>
    <td><img src="docs/shots/06-order-tracking.png" alt="Live order tracking"><p align="center"><b>Live order tracking</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/shots/11-vendor-orders.png" alt="Vendor order board"><p align="center"><b>Vendor order board</b></p></td>
    <td><img src="docs/shots/18-runner-jobs.png" alt="Runner job board"><p align="center"><b>Runner job board</b></p></td>
  </tr>
  <tr>
    <td><img src="docs/shots/08-drivers.png" alt="Driver directory"><p align="center"><b>Driver directory</b></p></td>
    <td><img src="docs/shots/21-admin-overview.png" alt="Admin dashboard"><p align="center"><b>Admin dashboard</b></p></td>
  </tr>
</table>

More screens are in [`docs/shots`](docs/shots).

## Quick start

**You need:** Java 21+, Apache Tomcat 11, MySQL 8.0 and Eclipse IDE for Enterprise Java and Web Developers.

1. **Clone** the repository.
   ```bash
   git clone https://github.com/ekmelss/StudentHub.git
   ```
2. **Configure.** In `src/main/webapp/WEB-INF/`, copy `studenthub.properties.example` to `studenthub.properties` and set `db_pass` and `admin_password`.
3. **Import** into Eclipse with *File → Import → Existing Projects into Workspace*, and set *Targeted Runtimes* to Apache Tomcat v11.0.
4. **Run** with *Run As → Run on Server*, then open <http://localhost:8080/StudentHub/>.

The database and tables are created on the first run, with only the admin account. Log in with the `admin_email` and `admin_password` from your settings.

<details>
<summary><b>Testing without real emails or payments</b></summary>

- **Email:** leave `smtp_host` empty and verification codes appear on screen and in the Tomcat console. Add SMTP settings (for example a Gmail app password) to send real emails.
- **Payments:** `pay_mode=demo` shows a test screen where you pick Paid, Cancelled or Failed. Set `pay_mode=toyyibpay` with your ToyyibPay secret and category code for real FPX (use the sandbox while testing).

</details>

<details>
<summary><b>Try the full flow</b></summary>

1. Register a **vendor**, upload hygiene documents, and approve them as the **admin**.
2. As the vendor, pay for a plan, add menu items and open the store.
3. Register a **student** (`@student.uitm.edu.my`), order from the stall and pay.
4. Register a second student, apply as a **runner**, get approved, then accept and deliver the job with the 4-digit code.
5. Rate the order, or apply as a **driver** and publish a listing.

</details>

## Tech stack

| Layer | Technology |
|---|---|
| Back end | Java Servlets, JavaBeans and DAOs (JDBC with PreparedStatement) |
| Views | JSP with JSTL and custom tag files, no Java code in pages |
| Server and data | Apache Tomcat 11 · MySQL 8.0 |
| Front end | Plain CSS and JavaScript · three.js 3D campus map · installable web app manifest |
| Payments | ToyyibPay FPX, with a demo mode |

<details>
<summary><b>Project structure (MVC)</b></summary>

```
src/main/java/com/studenthub/
├─ model/       JavaBeans: User, Vendor, MenuItem, Order, Cart, Driver, Payment, Report …
├─ dao/         All SQL lives here
├─ controller/  One servlet per feature, all extending BaseServlet
├─ filter/      EncodingFilter → AuthFilter (login and role) → CsrfFilter
└─ util/        Settings, payments, email, uploads, validation, formatting

src/main/webapp/
├─ WEB-INF/views/  JSP pages for student, runner, driver, vendor and admin
├─ WEB-INF/tags/   Reusable tags (icons, dialogs, chips)
├─ WEB-INF/sql/    schema.sql, run on first start
└─ assets/         CSS, JavaScript and images
```

Requests pass through the filters to a servlet, which calls the DAOs and forwards to a JSP. Forms redirect after success (Post/Redirect/Get). See the [database diagram](docs/erd.png) and [main flow](docs/flow.png).

</details>

## Security

- 🔒 Passwords hashed with **bcrypt**; accounts lock for 15 minutes after 5 failed logins.
- 🧱 **PreparedStatement** everywhere, escaped output and **CSRF** tokens on every form.
- 🍪 New session ID at login, **HttpOnly** cookie and a 60-minute idle timeout.
- 📎 Uploads checked by **file content** (JPG, PNG, PDF only), stored outside the web folder under random names.
- 📝 Every admin action goes into an **audit log**.

## Tests

93 JUnit 5 tests cover the utility classes: validation, password hashing, formatting, settings, upload checks and the catalog of prices and statuses.

In Eclipse, right-click `src/test/java` and choose *Run As → JUnit Test*. The tests are not deployed to Tomcat.

## About

Built by Group A4CS2304B at UiTM Tapah for CSC577 (Software Engineering) and CSC584 (Enterprise Programming).
