# StudentHub

**A campus food delivery and driver directory platform for UiTM Tapah students.**

StudentHub brings campus food vendors, student runners and student drivers together in one web app. Students order food for pickup or hostel delivery, pay online and track the order live. Verified students can earn extra income as runners, or list themselves as drivers that other students can contact for a ride. Vendors get a low-cost online storefront, and administrators verify users and keep the platform safe.

![Food marketplace](docs/shots/03-food.png)

## Features

| Role | What they can do |
|---|---|
| **Student** | Browse and filter stalls, order for pickup or delivery, apply discount codes, pay online (FPX), track orders live, rate vendors and runners, find and contact drivers, report food safety issues |
| **Runner** | Accept delivery jobs (up to 2 at a time), update the delivery status, confirm delivery with the student's 4-digit code, answer hygiene spot checks, view earnings |
| **Driver** | Create a listing, pay a listing fee (7 days, 30 days or a semester), switch between Available and Unavailable |
| **Vendor** | Manage the storefront and menu, accept orders on a kanban board, mark items sold out, view sales and export CSV, submit hygiene documents |
| **Administrator** | Approve runners, drivers and vendor hygiene, handle reports, manage accounts, view statistics, record refunds, create discount codes |

One account can hold several roles: a student who is approved as a runner or driver switches between pages without registering again.

**HubSafe** is the hygiene system. Vendors submit hygiene documents for approval, runners answer short spot checks at pickup, and each stall shows a hygiene score. A stall that receives 3 food safety reports within 30 days is flagged for the administrator.

## Screenshots

| Stall and cart | Order tracking |
|---|---|
| ![Stall and cart](docs/shots/04-stall-cart.png) | ![Order tracking](docs/shots/06-order-tracking.png) |
| **Vendor order board** | **Runner jobs** |
| ![Vendor order board](docs/shots/11-vendor-orders.png) | ![Runner jobs](docs/shots/18-runner-jobs.png) |
| **Driver directory** | **Admin overview** |
| ![Driver directory](docs/shots/08-drivers.png) | ![Admin overview](docs/shots/21-admin-overview.png) |

More screens are in [`docs/shots`](docs/shots).

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 21 or later |
| Web | Jakarta Servlet 6.1, JSP with JSTL 3.0 (no Java code in pages) |
| Server | Apache Tomcat 11 |
| Database | MySQL 8.0 through JDBC with PreparedStatement |
| Front end | Plain CSS and JavaScript, three.js for the 3D campus view, installable web app manifest |
| Payments | ToyyibPay (FPX online banking), with a demo mode for testing |
| Security | bcrypt password hashing, CSRF tokens, role-based access filter |

## Architecture

StudentHub follows the **Model-View-Controller (MVC)** pattern.

```
src/main/java/com/studenthub/
├─ model/       JavaBeans: User, Vendor, MenuItem, Order, Cart, Driver, Payment, Report, ...
├─ dao/         Data Access Objects. All SQL lives here (PreparedStatement only)
├─ controller/  Servlets, one per page or feature, all extending BaseServlet
├─ filter/      EncodingFilter → AuthFilter (login and role) → CsrfFilter
└─ util/        Settings, payments, email, uploads, input checks, formatting

src/main/webapp/
├─ WEB-INF/views/   JSP pages by role: student, runner, driver, vendor, admin, common
├─ WEB-INF/tags/    Reusable tag files (icons, dialogs, chips)
├─ WEB-INF/sql/     schema.sql, run automatically on first start
└─ assets/          CSS, JavaScript and images
```

A request flows through the filters, then a servlet calls the DAOs, sets the results as request attributes and forwards to a JSP view. Form posts redirect after success (Post/Redirect/Get), so refreshing never submits twice.

The database diagram is in [`docs/erd.png`](docs/erd.png) and the main flow is in [`docs/flow.png`](docs/flow.png).

## Getting started

### Requirements

- Java 21 or later
- Apache Tomcat 11
- MySQL 8.0
- Eclipse IDE for Enterprise Java and Web Developers (recommended)

### Setup

1. **Clone the repository.**
   ```bash
   git clone https://github.com/ekmelss/StudentHub.git
   ```
2. **Create your settings file.** Copy `src/main/webapp/WEB-INF/studenthub.properties.example` to `studenthub.properties` in the same folder. Set at least `db_pass` (your MySQL password) and `admin_password`.
3. **Start MySQL.** The database and tables are created automatically on the first run. Only the administrator account is created; there is no demo data.
4. **Import into Eclipse.** Choose *File → Import → Existing Projects into Workspace*, then set *Properties → Targeted Runtimes* to Apache Tomcat v11.0.
5. **Run.** Choose *Run As → Run on Server → Tomcat v11.0*, then open http://localhost:8080/StudentHub/.
6. **Log in as administrator** with the `admin_email` and `admin_password` from your settings file.

### Testing without email or real payments

- **Email:** if `smtp_host` is empty, verification codes are shown on screen and printed in the Tomcat console. Fill in the SMTP settings (for example a Gmail app password) to send real emails.
- **Payments:** `pay_mode=demo` shows a test payment screen where you choose Paid, Cancelled or Failed, and no money moves. Set `pay_mode=toyyibpay` with your ToyyibPay secret and category code to use real FPX payments (use the ToyyibPay sandbox while testing).

### Try the full flow

1. Register as a **vendor**, upload hygiene documents, then approve them as the **administrator**.
2. As the vendor, pay for a plan, add menu items and open the store.
3. Register a **student** with an `@student.uitm.edu.my` email, order from the stall and pay.
4. Register another student, apply for the **runner** role, approve it, then accept and deliver the job with the student's 4-digit code.
5. Rate the order as the student, or apply for the **driver** role and create a listing.

## Tests

JUnit 5 unit tests in [`src/test/java`](src/test/java) cover the utility classes: input checks, password hashing, formatting, settings, upload type checks, and the prices and statuses in the catalog. Many tests check a rule from the requirements, such as bcrypt cost 10, the RM5 / RM15 / RM40 listing fees and the order status timeline.

| Test class | What it checks |
|---|---|
| `ValidatorTest` | Malaysian phone numbers, emails, dates, times, safe text cutting |
| `PasswordUtilTest` | bcrypt hashing, password strength, random codes, SHA-256 |
| `FmtTest` | Ringgit amounts, Malaysia time, order codes, WhatsApp links |
| `CatalogTest` | Delivery fees, driver and vendor plans, order timelines, commission rates |
| `AppConfigTest` | Settings defaults, trimming, booleans and numbers |
| `UploadsTest` | File type detection from content, so a script renamed to `.jpg` is rejected |

**In Eclipse:** right-click `src/test/java` and choose *Run As → JUnit Test*. The tests are not deployed to Tomcat.

**From the command line** (with the [JUnit console launcher](https://central.sonatype.com/artifact/org.junit.platform/junit-platform-console-standalone) and the Jakarta Servlet API jar):

```bash
javac -d out/main -cp "servlet-api.jar:src/main/webapp/WEB-INF/lib/*" $(find src/main/java -name "*.java")
javac -d out/test -cp "out/main:src/main/webapp/WEB-INF/lib/*:junit.jar" $(find src/test/java -name "*.java")
java -jar junit.jar execute --class-path "out/test:out/main:servlet-api.jar:src/main/webapp/WEB-INF/lib/*" --scan-class-path out/test
```

## Security

- Passwords are stored as bcrypt hashes. Accounts lock for 15 minutes after 5 failed logins.
- Every query uses PreparedStatement, all output is escaped, and every form post needs a valid CSRF token.
- The session ID changes at login, the session cookie is HttpOnly, and sessions end after 60 minutes of inactivity.
- Uploads accept only JPG, PNG and PDF, checked by file content. Files are stored outside the web folder under random names, and private documents are shown only to their owner and the administrator.
- Every administrator action is recorded in an audit log, and suspended users are logged out at their next request.

## About

Built by Group A4CS2304B at UiTM Tapah as a group project for CSC577 (Software Engineering) and CSC584 (Enterprise Programming).
