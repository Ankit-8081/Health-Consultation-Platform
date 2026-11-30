<div align="center">

# 🩺 Online Health Consultation Platform

**Book a doctor, get advice, keep your records and chat securely, all in one place.**

A role-based healthcare consultation system for patients, doctors and administrators.

[![CI](https://github.com/Ankit-8081/Health-Consultation-Platform/actions/workflows/ci.yml/badge.svg)](https://github.com/Ankit-8081/Health-Consultation-Platform/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-007670?logo=openjdk&logoColor=white)
![Tomcat](https://img.shields.io/badge/Tomcat-10.1-004d47)
![MySQL](https://img.shields.io/badge/MySQL-8-22c55e?logo=mysql&logoColor=white)
![Tests](https://img.shields.io/badge/unit%20tests-190%2B-22c55e)
![License](https://img.shields.io/badge/License-MIT-yellow)

[Features](#-features) · [Architecture](#-architecture) · [Quick start](#-quick-start) · [Demo accounts](#-demo-accounts) · [Screenshots](#-screenshots) · [Team](#-team)

<img src="docs/screenshots/landing.png" alt="Landing page" width="860">

</div>

---

## 💡 Why this project

Booking a consultation by phone means guessing who is free, hoping the slot is really yours and having no record afterwards. This platform turns that into one safe, self-service flow, and covers the **whole consultation loop**:

> Register → find a **verified** doctor → book a free slot → get reminded → consult → read advice → **message your doctor** → keep your health records

It is a layered Servlet/JSP application with the rules built in: no double booking, strict role checks, private doctor notes and an audit trail.

---

## ✨ Features

### 🧑‍💼 Patient
| | |
|---|---|
| 📅 **Book consultation** | Pick a verified doctor, a date and a free slot. Booking is one transaction with row locking. |
| 📋 **My appointments** | Upcoming and past visits. Cancel before the cut-off and the slot opens again. |
| 💊 **Medical advice** | Advice, prescription and follow-up date from every consultation. Private notes are never shown. |
| 🗂️ **Health records** | Allergies, conditions, medications, lab results and vaccinations. |
| 💬 **Messages** | Secure chat with any doctor you have an appointment with. Unread count on the dashboard. |
| 👤 **Profile** | Contact details, date of birth, blood group, emergency contact. |

### 🧑‍⚕️ Doctor
| | |
|---|---|
| 🗓️ **Schedule** | Weekly working hours. Overlapping or invalid hours are rejected. |
| 🩺 **Consultations** | Write advice, prescription, follow-up and **private notes**. The patient is notified. |
| 🗂️ **Patient records** | View records of your own patients only. Every view is logged. |
| 💬 **Messages** | Reply to patients, with an unread counter. |
| ✅ **Verification status** | A banner shows whether you are pending, verified or rejected (with the reason). |

### 🛠️ Admin
| | |
|---|---|
| 📊 **Dashboard** | Live user and booking counts, recent activity, pending verifications. |
| 👥 **Users** | Search, activate or deactivate, create professional accounts. |
| ✅ **Doctor verification** | New doctors start *pending* and cannot be booked until approved. Rejection needs a reason. |
| 📅 **Appointments** | Filter by status and date, cancel any booking. |
| ⚙️ **Settings** | Slot length, daily limit, booking window, cancellation cut-off. |
| 📈 **Analytics** | Users by role, bookings per day, top doctors and the audit log. |

Long lists are split into pages of 10 and filters stay on every page.

### 🛡️ Security
- **BCrypt** password hashing and `PreparedStatement` for every query
- **CSRF token** on every form, checked by a filter before any servlet runs
- **Login lock-out**: 5 wrong passwords block that email for 5 minutes
- **Role checks on the server** for every URL, output escaped on every page
- **Audit log** for record views, advice, verification and admin actions
- Messaging is limited to a patient and a doctor who share an appointment, enforced in the service layer

### ⏰ Background reminders
A background thread checks every minute and logs a reminder for appointments starting within the hour. It stops cleanly when the application stops.

---

## 🧠 Architecture

```mermaid
flowchart LR
    B["Browser"] --> F["Filters: CSRF, Auth, Role"]
    F --> S["Servlets: validate and redirect"]
    S --> V["Services: business rules"]
    V --> D["DAOs: JDBC and PreparedStatement"]
    D --> M[("MySQL 8")]
    S --> J["JSP and JSTL views"]
    style B fill:#E6F4F1,stroke:#007670,color:#004d47
    style F fill:#007670,stroke:#004d47,color:#ffffff
    style S fill:#007670,stroke:#004d47,color:#ffffff
    style V fill:#004d47,stroke:#002d2a,color:#ffffff
    style D fill:#004d47,stroke:#002d2a,color:#ffffff
    style M fill:#22c55e,stroke:#166534,color:#042f2e
    style J fill:#E6F4F1,stroke:#007670,color:#004d47
```

| Layer | Responsibility |
|---|---|
| **Filters** | `CsrfFilter` → `AuthFilter` → `RoleFilter` (by URL prefix `/admin/`, `/pro/`, `/patient/`) |
| **Servlets** | Read the request, validate input, call a service, redirect (Post-Redirect-Get with flash messages). No SQL. |
| **Services** | Booking and slot rules, verification, messaging permissions, transactions, login lock-out |
| **DAOs** | All SQL in one place |
| **Views** | JSP in `WEB-INF/views`, only reachable through a servlet. Shared header, sidebar and footer. |

More diagrams (ER, use cases, flows) are in [`docs/diagrams`](docs/diagrams).

---

## 🛠️ Tech stack

| | |
|---|---|
| Language | Java 17 |
| Web | Jakarta Servlet 6, JSP, JSTL |
| Database | MySQL 8, JDBC |
| Server | Apache Tomcat 10.1 |
| Build | Maven |
| Auth | BCrypt (jBCrypt) |
| Testing | JUnit 5, Mockito |
| CI | GitHub Actions (`mvn -B verify` on every pull request) |

---

## 🚀 Quick start

You need **JDK 17**, **Maven 3.9+**, **MySQL 8**, **Tomcat 10.1** (not 9) and Git.

**1. Clone**
```bash
git clone https://github.com/Ankit-8081/Health-Consultation-Platform.git
cd Health-Consultation-Platform
```

**2. Create the database**
```bash
mysql -u root -p < docs/schema.sql
mysql -u root -p healthdb < docs/seed.sql
```

**3. Configure the connection**
```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```
```properties
db.url=jdbc:mysql://localhost:3306/healthdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.user=root
db.password=your_password
```
This file is git-ignored, so your password stays on your machine.

**4. Build and test** (the tests need no database)
```bash
mvn clean package
```

**5. Run**
Copy `target/health-consult.war` into Tomcat's `webapps/`, start Tomcat and open
**http://localhost:8080/health-consult/**

<details>
<summary><b>Upgrading an existing database?</b></summary>

If you created the database before messaging and doctor verification existed, run these once instead of recreating it:

```bash
mysql -u root -p < docs/migration-verification.sql
mysql -u root -p < docs/migration-messaging.sql
```

The messaging migration replaces the old appointment-based `messages` table (it only held demo rows).
</details>

---

## 🔑 Demo accounts

Password for every account: `Password@123`

| Role | Email |
|---|---|
| Patient | `priya@health.example` (also `arjun@`, `neha@`) |
| Doctor | `asha@health.example` (also `rohan@`) |
| Admin | `admin@health.example` |

A 6-minute walkthrough with exact clicks is in [`docs/DEMO.md`](docs/DEMO.md).

**Try this:** create a doctor as admin, see that patients cannot book them, approve them, then book as a patient and exchange a message.

---

## 📸 Screenshots

| Patient dashboard | Book consultation |
|---|---|
| <img src="docs/screenshots/patient-dashboard.png" alt="Patient dashboard"> | <img src="docs/screenshots/bookconsultation.png" alt="Book consultation"> |

| My appointments | Doctor dashboard |
|---|---|
| <img src="docs/screenshots/appointments.png" alt="My appointments"> | <img src="docs/screenshots/pro-dashboard.png" alt="Doctor dashboard"> |

| Doctor schedule | Login |
|---|---|
| <img src="docs/screenshots/schedule.png" alt="Doctor schedule"> | <img src="docs/screenshots/login.png" alt="Login"> |

---

## 🧪 Testing

- **190+ unit tests** covering services, utilities and security rules, run without a database through in-memory fakes
- GitHub Actions builds and tests every pull request, and nothing is merged without a green check and one approval
- Run locally: `mvn clean test`

---

## 📁 Project structure

```text
Health-Consultation-Platform
├── docs/                      SRS, UI spec, diagrams, screenshots, schema, seed, migrations, DEMO.md
├── src/main/java/com/healthconsult/
│   ├── dao/  filter/  model/  service/  servlet/  thread/  util/  exception/
├── src/main/resources/        db.properties.example
├── src/main/webapp/
│   ├── WEB-INF/views/         admin · patient · pro · common
│   ├── WEB-INF/include/       header, sidebar, footer, flash, pager
│   └── css/  js/
├── src/test/java/             unit tests
├── .github/workflows/ci.yml
└── pom.xml
```

---

## 🗺️ Roadmap

- [ ] Live push updates and attachments in messaging
- [ ] Document upload for doctor verification
- [ ] Printable consultation summary
- [ ] Email and SMS reminders
- [ ] Docker setup and hosted deployment

---

## 🤝 Contributing

Fork the repository, create a branch, run `mvn clean package` and open a pull request. Nobody pushes straight to `main`.

## 📄 License

Released under the [MIT License](./LICENSE).

## 👥 Team

| | |
|---|---|
| **Ankit Raj** | Team lead: backend, architecture and integration |
| **Aditya** | Authentication and booking |
| **Jannat** | Frontend, UI/UX |
| **Monal** | DevOps, testing and CI |
