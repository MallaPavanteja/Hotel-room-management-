# Haven Hotel — Hotel Room Management System (Updated V6)

A full-stack **Java web application** that simplifies hotel room administration and customer reservations through a unified login system, role-based dashboards, database-backed availability counts, multi-room booking, and persistent MySQL storage.

The project is built using **Java 21, JDBC, MySQL, Java Servlets, JSP, JSTL, HTML, CSS, JavaScript, and Apache Tomcat 9.0.124**. It is organized as an Eclipse Dynamic Web Project and follows a layered Model–View–Controller (MVC) architecture.

**GitHub repository:** [MallaPavanteja/Hotel-room-management-](https://github.com/MallaPavanteja/Hotel-room-management-)

**Updated V6 highlights:** retain multi-room booking and zero-availability cards, and add the administrator **Customers** page with customer IDs, names, emails, total and active reservations, search/filter, and a red trash icon. The original project structure is unchanged: **74 files, zero new files, zero removed files, and no extra dependencies**. The manual delete feature is enabled; optional automatic one-month cleanup is off by default.

> **Existing V6 installation:** back up your database and execute only the marked **EXISTING V6 DATABASE UPGRADE** section at the bottom of [hotel_db.sql](database/hotel_db.sql) before redeploying. Configure your local MySQL password through the Tomcat environment; the ZIP does not embed a personal database password.

[Explore the interactive HTML layout](preview/HotelRoomManagement-v6-Layout.html) (download and open locally to run the simulation). See [Installation and Setup](#installation-and-setup) to run the complete Java/MySQL application.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Problem Statement](#problem-statement)
- [Objectives](#objectives)
- [Key Features](#key-features)
- [Admin Customer Management](#admin-customer-management)
- [Multi-Room Booking and Availability](#multi-room-booking-and-availability)
- [User Roles and Permissions](#user-roles-and-permissions)
- [Application Workflow](#application-workflow)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Database Design](#database-design)
- [Project Structure](#project-structure)
- [Servlet Routes](#servlet-routes)
- [Installation and Setup](#installation-and-setup)
- [Login and Demonstration](#login-and-demonstration)
- [Interactive HTML Preview](#interactive-html-preview)
- [Screenshots for GitHub](#screenshots-for-github)
- [Validation and Security](#validation-and-security)
- [Testing and Verification](#testing-and-verification)
- [Troubleshooting](#troubleshooting)
- [Publishing to GitHub](#publishing-to-github)
- [Limitations and Future Enhancements](#limitations-and-future-enhancements)
- [Version History](#version-history)
- [Project Review and Viva](#project-review-and-viva)
- [Conclusion](#conclusion)

## Project Overview

Haven Hotel Room Management System is a Java-based web application designed to manage the details, availability, and reservations of hotel rooms. It provides a single interface for both hotel administrators and customers.

Administrators maintain hotel room records, update prices and availability, manage reservations, and view and remove eligible registered customer accounts without losing booking history. Customers create their own accounts, browse room groups with current availability counts, select the quantity they want to reserve, and review or cancel their individual bookings. Groups remain visible even when fully booked.

The application automatically determines the role of an authenticated user from the database and redirects the user to the correct dashboard. Customers cannot access administrator functions.

The system persists user, room, and booking information in MySQL through JDBC. It demonstrates servlet request handling, JSP-based presentation, validation, session management, role-based authorization, DAO interfaces and implementations, and transaction-based updates.

## Problem Statement

Managing hotel room information manually can lead to incorrect availability records, inconsistent pricing, duplicated reservations, and difficulties in tracking customers' bookings. A hotel needs an organized system in which administrators can maintain room details while customers can independently check availability and reserve rooms.

This project addresses the problem by maintaining a centralized room inventory and synchronizing booking status with room availability. Once a customer reserves one or more rooms, the selected rooms are marked unavailable; cancellation or completion makes each released room available again. Showing zero availability rather than hiding sold-out groups helps customers understand why booking is disabled.

## Objectives

1. Develop a web-based hotel room management system using Java web technologies.
2. Store room numbers, room types, nightly prices, and availability in a relational database.
3. Provide a unified login page with automatic role-based redirection.
4. Allow customers to register with their own email addresses and passwords.
5. Provide administrators with complete room CRUD (Create, Read, Update, Delete) operations.
6. Enable customers to reserve one or more rooms at the same rate and track their own reservations.
7. Prevent conflicting active reservations and protect role-restricted operations.
8. Calculate room availability and price from actual room inventory.
9. Show sold-out room groups and a clear no-availability message instead of an empty dashboard.
10. Demonstrate MVC architecture and reliable JDBC database operations.
11. Provide an admin-only customer list and safe account deletion.
12. Keep the existing V6 source file structure unchanged.

## Key Features

### Authentication and account management

- A single Login page for both administrators and customers.
- Customer self-registration using name, unique email, password, and confirmation.
- Password verification using stored salted hashes.
- Automatic redirection based on the user's role stored in MySQL.
- Validation of incorrect credentials and duplicate email addresses.
- Session-based authentication and logout.

### Administrator dashboard

- Summary of total, available, and unavailable rooms.
- Display the complete hotel room inventory.
- Add new rooms with room number, room type, nightly price, and availability.
- Edit and update existing room records.
- Delete rooms that do not have active reservations.
- Search by room number and filter by room type or availability.
- View all customer bookings, customer details, booking statuses, and recorded nightly prices.
- Complete an active reservation to release its room.
- Prevent booked rooms from being deleted or prematurely marked available.
- View registered customers, account identifiers, customer name and email, total bookings, active bookings and eligibility.
- Search customers by name or email and filter by active reservations or eligible status.
- Delete eligible customer accounts via a confirmed trash-icon button.
- Disable deletion while active bookings remain and preserve anonymous booking history.
- Optionally run a daily one-calendar-month cleanup task, when explicitly enabled.

### Customer dashboard

- Register a personal account rather than using a predefined customer login.
- View room cards grouped by exact room type and nightly price, with room numbers for currently available rooms.
- See the total available room count and the available quantity for each group.
- Select a room quantity from 1 up to the currently available count.
- Calculate the total price per night automatically in JavaScript.
- Book multiple rooms at the selected type and rate in one transaction; each physical room receives a separate booking record.
- View sold-out room cards marked **Unavailable**, with a zero count, disabled quantity selector, and disabled **No rooms available** button.
- Display **No rooms available right now** when the total inventory has no available rooms.
- Refresh availability to see changes made by the admin, other bookings, cancellations, and completed bookings.
- View personal booking history under **My bookings**.
- Cancel an active personal booking.
- Automatically release a room upon cancellation.
- Sign out and return to the common login page.

### Room types

| Room Type | Description |
|---|---|
| Single | Room category intended for an individual guest |
| Double | Room category intended for two guests |
| Deluxe | Upgraded room category |
| Suite | Premium room category |

These are selectable categories, not a guarantee of room capacity or specific amenities. Room numbers, prices, and availability are managed by the administrator.

## Admin Customer Management

After signing in as administrator, click **Customers** in the existing navigation header. This page is an additional view of the existing `bookings.jsp`, rendered by `BookingServlet.java`. There is no new servlet class, JSP, Java package, SQL file or JAR.

### Customer dashboard fields and actions

| Field | Meaning |
|---|---|
| Customer ID | Unique customer account ID |
| Customer name and email | Registered name and email address |
| Total bookings | Count of booking records including completed and cancelled reservations |
| Active bookings | Count of bookings with status BOOKED |
| Status | Active booking (protected) or Eligible (no active bookings) |
| Delete | Trash icon and confirmation; disabled when an active booking exists |
| Automatic deletion | Displayed only when optional cleanup is enabled |

The header summary shows the number of registered customers, customers with active bookings and customers eligible for deletion. The search and status selectors are independent of the room inventory search.

### Manual deletion and booking history

1. The administrator selects an eligible customer and clicks **Delete**.
2. The browser displays the confirmation that personal details and login access will be removed while booking history is retained.
3. The POST request to `/admin/customers/delete` carries the customer ID and a session CSRF token.
4. The server checks authorization, locks the customer row, verifies that there is no active booking, and performs the update within a transaction.
5. The account row keeps its original ID to preserve foreign-key relationships. The name becomes `Deleted customer`, the email becomes NULL, the password hash is replaced with a non-authenticating marker, and `deleted_at` is set.
6. The deleted account disappears from the admin Customers list. Historic booking records continue to reference the anonymized account, and the old login session is rejected on the next protected request. A new account may register using the email again.

| Situation | Result |
|---|---|
| Customer has an active booking | Delete is disabled; a forged POST is also rejected |
| Customer has no active bookings | Admin can delete the account after confirmation |
| Customer has only completed/cancelled bookings | Personal details removed; reservation history kept |
| Admin account ID submitted | Rejected, administrator cannot be deleted via this action |
| Customer attempts admin route | HTTP 403 |
| Deleted customer tries old password | Login rejected |
| Previously deleted email registers again | A new customer ID is created |

The application does not physically delete booking rows or remove occupied rooms to delete a customer. Use test accounts during review and avoid deleting real customer information without authority.

```mermaid
flowchart TD
    A[Admin opens Customers] --> B[Find customer by name or email]
    B --> C{Active booking?}
    C -->|Yes| D[Delete disabled]
    C -->|No| E[Confirm delete]
    E --> F[POST with CSRF token]
    F --> G[Lock customer and recheck status]
    G --> H{Still eligible?}
    H -->|No| D
    H -->|Yes| I[Anonymize account and disable login]
    I --> J[Preserve booking history and refresh list]
```

### Optional automatic one-month cleanup

The manual Delete button is available immediately. Automatic cleanup is **disabled by default** to avoid unexpected account removal; enable it only when the desired retention procedure has been confirmed.

Set the Tomcat launch environment variable:

```text
HOTEL_CUSTOMER_AUTO_CLEANUP=true
```

The existing `BookingServlet` starts a scheduled task when the application is deployed. It first runs after 30 seconds and then checks once every 24 hours while Tomcat is running; it stops on application shutdown. The task uses the same transactional deletion safeguards as manual deletion. A customer is eligible one calendar month after the latest completed or cancelled booking, provided no active reservation remains. Accounts with no booking history are not automatically deleted. The migration assigns the migration time to older closed bookings without a recorded closure timestamp, so they are not immediately expired.

When enabled, the Customers page displays the calculated deletion date. With the environment variable absent or false, no scheduled deletion occurs. The HTML layout intentionally demonstrates manual deletion only. Do not enable automatic removal for real data until your retention policy and live MySQL tests are approved.

## Multi-Room Booking and Availability

### How room grouping works

Each physical room is stored separately in the `rooms` table. The customer dashboard groups records by **room type and exact nightly price**, rather than treating every record as a separate card.

For example, consider the following illustrative inventory (these are demonstration records, not the default SQL sample data):

| Room number | Room type | Rate/night | Available |
|---|---|---:|:---:|
| 301 | Single | ₹2,500.00 | Yes |
| 302 | Single | ₹2,500.00 | Yes |
| 303 | Single | ₹2,500.00 | Yes |
| 202 | Suite | ₹6,500.00 | Yes |
| 400 | Suite | ₹6,500.00 | Yes |
| 101 | Single | ₹1,200.00 | No |

The dashboard displays a Single group at ₹2,500 with **3 rooms available**, a Suite group at ₹6,500 with **2 rooms available**, and a separate Single group at ₹1,200 with **0 rooms available**. Total available inventory is 5 rooms. Different nightly prices are never combined into one booking group.

### Quantity and price calculation

A customer selecting 2 rooms from the ₹2,500 Single group sees:

```text
Nightly rate per room = ₹2,500.00
Selected rooms        = 2
Total per night       = ₹5,000.00
```

The browser updates the displayed total using the selected quantity and nightly rate. The Java backend validates the selected type, rate and quantity independently and reserves matching available rooms from MySQL, so the browser display is not the authority for availability or price. A successful multi-room reservation creates one booking per assigned room. Cancellation and completion operate on individual booking records.

### Availability count example

| Operation | Available rooms in the ₹2,500 Single group |
|---|---:|
| Initial inventory | 3 |
| Customer books 2 rooms | 1 |
| Customer books the final room | 0 |
| Admin adds an available room at the same rate and type | 1 |
| Customer cancels one active booking | 2 |
| Admin marks a free room unavailable | 1 |

Counts are derived from the current database records on each customer dashboard request. There is no separate manually maintained room-count column.

### Fully booked room cards — V6

When a group reaches zero available rooms:

- The existing room card stays visible, including the room type and nightly rate.
- The badge changes from **Available** to **Unavailable**.
- The card shows **0 rooms available**.
- The quantity control displays 0 rooms and is disabled.
- The total price is shown as a dash, because no booking can be made.
- The booking button displays **No rooms available** and cannot be clicked.
- The room group becomes bookable again when a matching room is released or an available room is added.

When **all** groups have zero availability, the dashboard also shows a prominent **No rooms available right now. Check again later or review your bookings.** message. If the admin has deleted every physical room record, the page additionally states that no rooms have been added yet. A group disappears only when there are no remaining room records of that type and rate.

Use **Refresh availability**, or return to the customer dashboard, to load the latest database state. Updates are not pushed continuously to an already-open browser tab.

### Reservation workflow

```mermaid
flowchart TD
    A[Customer opens room dashboard] --> B[Group inventory by room type and nightly price]
    B --> C{Available count greater than zero?}
    C -->|No| D[Keep sold-out card visible]
    D --> E[Disable quantity and booking]
    C -->|Yes| F[Select allowed quantity]
    F --> G[Display total nightly price]
    G --> H[Confirm booking]
    H --> I[Server locks matching available rooms]
    I --> J{Enough matching rooms?}
    J -->|No| K[Reject and roll back reservation]
    J -->|Yes| L[Create individual bookings and mark rooms unavailable]
    L --> M[Commit transaction and redirect to My bookings]
    K --> N[Return to refreshed availability]
    M --> N
    N --> B
```

## User Roles and Permissions

| Operation | Administrator | Customer |
|---|:---:|:---:|
| Login and logout | Yes | Yes |
| Self-registration | No | Yes |
| View complete room inventory | Yes | No |
| Browse room groups and availability counts | Yes, through inventory filters | Yes |
| Add rooms | Yes | No |
| Update room details | Yes | No |
| Delete unbooked rooms | Yes | No |
| Change room availability | Yes, subject to active booking protection | No |
| Book one or more available rooms | No | Yes |
| View all customer bookings | Yes | No |
| View personal bookings | No | Yes |
| Cancel a personal active booking | No | Yes |
| Complete customer bookings | Yes | No |
| View customer list and booking counts | Yes | No |
| Delete eligible registered customer accounts | Yes | No |

The role is determined by the server, not selected by the user during login.

## Application Workflow

### Unified login and registration

```mermaid
flowchart TD
    A[Open Haven Hotel] --> B[Shared login page]
    B --> C{New customer?}
    C -->|Yes| D[Create account]
    D --> E[Validate and save customer]
    E --> B
    C -->|No| F[Enter email and password]
    F --> G{Credentials valid?}
    G -->|No| H[Display error]
    H --> B
    G -->|Yes| I{Stored account role}
    I -->|ADMIN| J[Admin room inventory]
    I -->|CUSTOMER| K[Available rooms]
    J --> L[Manage rooms and bookings]
    K --> M[Select quantity or view bookings]
    L --> N[Logout]
    M --> N
    N --> B
```

### Room booking lifecycle

```mermaid
stateDiagram-v2
    [*] --> Available: Room is available
    Available --> Booked: Customer reserves room
    Booked --> Available: Customer cancels booking
    Booked --> Available: Admin completes booking
    Available --> Unavailable: Admin disables availability
    Unavailable --> Available: Admin enables availability
```

The diagram describes the lifecycle of an individual physical room, including rooms reserved in a multi-room transaction. The room record itself stores a Boolean availability value. The booking record stores the separate reservation status: `BOOKED`, `CANCELLED`, or `COMPLETED`.

Booking in this version is immediate and exclusive. It is not a date-range reservation system, and the displayed nightly price is not an online payment.

## Technology Stack

| Technology | Version or Component | Purpose |
|---|---|---|
| Java | JDK 21 | Object-oriented programming, services, business logic |
| Java Servlets | Servlet API 4.0, `javax.servlet` | HTTP request processing, authentication, routing |
| JSP | JavaServer Pages | Dynamic server-rendered user interfaces |
| JSTL | JSTL 1.2 | JSP expressions, loops, conditions, and display formatting |
| JDBC | MySQL Connector/J 9.7.0 | Java-to-MySQL database connectivity |
| MySQL | 8.0+ | Persistent relational database |
| HTML and CSS | Responsive web layout | Forms, dashboards, tables, and visual styling |
| JavaScript | Browser-native JavaScript | Quantity selection, live price totals, reservation confirmation and interactive HTML preview |
| Apache Tomcat | 9.0.124 | Servlet and JSP web application container |
| Eclipse | Enterprise Java and Web Developers edition | Development, server configuration, project build |
| Git and GitHub | Version control and repository hosting | Source code collaboration and documentation |

The project includes JDBC and JSTL JARs in `WEB-INF/lib`. Maven is not required to import or run the supplied Eclipse project. Tomcat 9 provides the Servlet API.

## System Architecture

The application uses a layered MVC architecture to separate presentation, request handling, application logic, and database operations.

```mermaid
flowchart TD
    U[Web browser] --> F[Servlet filter and controllers]
    F --> S[Service layer]
    S --> D[DAO layer]
    D --> J[JDBC connection]
    J --> DB[(MySQL hotel_db)]
    DB --> D
    D --> S
    S --> F
    F --> V[JSP and JSTL views]
    V --> U
```

### Architecture layers

| Layer | Responsibility | Main Components |
|---|---|---|
| View | Render pages using model data and forms | JSP, JSTL, CSS |
| Controller | Receive GET/POST requests, coordinate services and responses | `AuthServlet`, `RoomServlet`, `BookingServlet` |
| Filter | Restrict protected endpoints by authenticated session role and check POST tokens | `AuthenticationFilter` |
| Service | Authentication, user and room validation, business operations | `AuthService`, `RoomServiceImpl`, `BookingService` |
| DAO | Database queries and persistence | `UserDaoImpl`, `RoomDaoImpl`, `BookingDaoImpl` |
| Model | Represent domain objects | `User`, `Room`, `RoomGroup`, `Booking` |
| Utility | JDBC connectivity, password hashing, session helpers | `DBConnection`, `PasswordUtil`, `SessionUtil` |
| Database | Retain users, room inventory and reservation information | MySQL |

A typical request is processed by a servlet, passed through the service and DAO layers, executed with JDBC, and forwarded to a JSP or redirected to another page.

### Customer dashboard implementation

| Component | V6 responsibility |
|---|---|
| `BookingServlet` | Loads room groups, calculates total available count, and forwards both values to the JSP; handles booking and release requests |
| `BookingService.roomGroups()` | Groups all room rows by room type plus exact nightly rate; creates a group even when every room in it is unavailable |
| `RoomGroup` | Holds the group's type, price, and currently available room numbers; exposes the available count |
| `BookingService.bookGroup()` | Validates type, rate and quantity before calling the booking DAO |
| `BookingDaoImpl.bookGroup()` | Locks matching available rooms, checks the requested quantity, reserves selected rows and commits or rolls back |
| `customer-rooms.jsp` | Displays both available and sold-out room cards, quantity options, the price total and the zero-inventory message |
| `style.css` | Styles availability badges, counts, quantity controls, responsive cards and disabled sold-out controls |

A group is a computed Java view model, not an additional table. The room inventory schema is retained. Updated V6 adds two timestamp columns to the existing users and bookings tables for deletion and optional retention; no new database tables are required.

## Database Design

**Database name:** `hotel_db`

The SQL initialization script is [`database/hotel_db.sql`](database/hotel_db.sql).

### Entity relationship diagram

```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : makes
    ROOMS |o--o{ BOOKINGS : referenced_by

    USERS {
        int id PK
        varchar name
        varchar email UK
        varchar password_hash
        timestamp deleted_at
        enum role
    }

    ROOMS {
        int id PK
        varchar room_number UK
        enum room_type
        decimal price
        boolean available
    }

    BOOKINGS {
        int id PK
        int room_id FK
        int customer_id FK
        varchar room_number
        enum room_type
        decimal price
        enum status
        timestamp created_at
        timestamp closed_at
        int active_room_id UK
    }
```

### Table: rooms

| Column | Data type | Description |
|---|---|---|
| id | INT | Auto-increment primary key |
| room_number | VARCHAR(15) | Unique room identifier |
| room_type | ENUM | Single, Double, Deluxe, Suite |
| price | DECIMAL(10,2) | Positive nightly price in INR |
| available | BOOLEAN | 1 if available; 0 if unavailable |

### Table: users

| Column | Data type | Description |
|---|---|---|
| id | INT | Auto-increment primary key |
| name | VARCHAR(100) | User's name |
| email | VARCHAR(120), nullable, unique | Registered email; NULL after account deletion |
| password_hash | VARCHAR(255) | Salted password hash; invalid marker after account deletion |
| deleted_at | TIMESTAMP, nullable | NULL for an active account; timestamp after anonymization |
| role | ENUM | ADMIN or CUSTOMER; new accounts default to CUSTOMER |

### Table: bookings

| Column | Data type | Description |
|---|---|---|
| id | INT | Auto-increment primary key |
| room_id | INT, nullable | Reference to rooms.id |
| customer_id | INT | Reference to users.id |
| room_number | VARCHAR(15) | Room number saved at reservation time |
| room_type | ENUM | Room type saved at reservation time |
| price | DECIMAL(10,2) | Nightly price saved at reservation time |
| status | ENUM | BOOKED, CANCELLED, COMPLETED |
| created_at | TIMESTAMP | Reservation creation timestamp |
| closed_at | TIMESTAMP, nullable | Set when completed or cancelled; used to calculate the retention deadline |
| active_room_id | INT, nullable, unique | Active booking room key; null after cancellation or completion |

Room number, room type, and price are recorded with the booking so subsequent room edits do not erase historical reservation details.

### Transaction handling

For a multi-room request, the booking DAO selects matching available rooms and locks them using a prepared query of the following form:

```sql
SELECT id, room_number, room_type, price, available
FROM rooms
WHERE room_type = ?
  AND price = ?
  AND available = TRUE
ORDER BY id
LIMIT ?
FOR UPDATE;
```

The placeholders represent the validated room type, nightly rate and requested quantity. The DAO checks that enough rooms were selected and that none has an active booking, inserts one booking per selected room, and marks each room unavailable within the same transaction. A failed quantity check or database/business error rolls back the operation rather than partially fulfilling it.

Cancellation and completion change the booking status, record the closure time, clear the active-room key, and release the corresponding room in a transaction. A booking transaction locks the customer row before locking rooms, and customer deletion takes the same account row lock; this protects against a new reservation racing account deletion. The nullable unique `active_room_id` key provides an additional database constraint against duplicate active bookings. The admin room update and delete operations also check active reservations. The application is designed to prevent double booking; concurrent behavior must still be verified against a live MySQL server.

### Useful verification queries

Check availability counts grouped by room type and nightly rate:

```sql
SELECT room_type, price,
       COUNT(*) AS total_rooms,
       SUM(CASE WHEN available = TRUE THEN 1 ELSE 0 END) AS available_rooms
FROM rooms
GROUP BY room_type, price
ORDER BY room_type, price;
```

This read-only query mirrors the grouping concept and returns zero-availability groups as well. The actual application computes these counts in the Java service/view model from the room rows. Review the booking status without revealing customer passwords:

```sql
SELECT id, room_number, room_type, price, status, created_at
FROM bookings
ORDER BY id DESC;
```

## Project Structure

The updated ZIP contains exactly **74 files**, matching the original V6 archive path-for-path. The following existing files contain the new functionality; the other source files, dependencies and JSP fragments are retained.

| Existing path | Responsibility in the customer update |
|---|---|
| `src/main/java/com/demo/controller/BookingServlet.java` | Customer list, search, delete requests and optional scheduled cleanup |
| `src/main/java/com/demo/model/User.java` | Customer summary fields and booking counts |
| `src/main/java/com/demo/dao/UserDao.java` | Customer list, account verification and deletion contracts |
| `src/main/java/com/demo/dao/UserDaoImpl.java` | SQL queries, transactional account anonymization and expiry detection |
| `src/main/java/com/demo/dao/BookingDaoImpl.java` | Active account locking and closure timestamps |
| `src/main/java/com/demo/filter/AuthenticationFilter.java` | Reject deleted-account sessions and enforce role/CSRF checks |
| `src/main/java/com/demo/util/DBConnection.java` | Environment-based password; no private credential embedded |
| `src/main/webapp/WEB-INF/views/bookings.jsp` | Customer management and existing booking pages |
| `src/main/webapp/WEB-INF/views/header.jspf` | Customers link in admin navigation |
| `src/main/webapp/css/style.css` | Customer table, account status and trash icon |
| `database/hotel_db.sql` | Fresh schema and existing-V6 upgrade section |
| `preview/HotelRoomManagement-v6-Layout.html` | Browser-only customer management demonstration |
| `README.md` | Complete project documentation |

The same existing `header.jspf` and `footer.jspf` are retained for shared navigation and footer. There is no separate customer JSP or customer servlet. Eclipse continues to compile the original classes and the WAR is regenerated from the updated web application.

```text
HotelRoomManagement/
│
├── .project
├── .classpath
├── .settings/
├── database/
│   └── hotel_db.sql
├── deploy/
│   └── HotelRoomManagement.war
├── preview/
│   └── HotelRoomManagement-v6-Layout.html
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/demo/
│       │       ├── controller/
│       │       │   ├── AuthServlet.java
│       │       │   ├── RoomServlet.java
│       │       │   └── BookingServlet.java
│       │       ├── dao/
│       │       │   ├── UserDao.java
│       │       │   ├── UserDaoImpl.java
│       │       │   ├── RoomDao.java
│       │       │   ├── RoomDaoImpl.java
│       │       │   ├── BookingDao.java
│       │       │   ├── BookingDaoImpl.java
│       │       │   └── RoomLocks.java
│       │       ├── exceptions/
│       │       │   ├── HotelException.java
│       │       │   └── RoomNotFoundException.java
│       │       ├── filter/
│       │       │   └── AuthenticationFilter.java
│       │       ├── model/
│       │       │   ├── User.java
│       │       │   ├── Room.java
│       │       │   ├── RoomGroup.java
│       │       │   └── Booking.java
│       │       ├── service/
│       │       │   ├── AuthService.java
│       │       │   ├── RoomService.java
│       │       │   ├── RoomServiceImpl.java
│       │       │   └── BookingService.java
│       │       └── util/
│       │           ├── DBConnection.java
│       │           ├── PasswordUtil.java
│       │           └── SessionUtil.java
│       │
│       └── webapp/
│           ├── index.jsp
│           ├── css/
│           │   └── style.css
│           ├── META-INF/
│           │   └── MANIFEST.MF
│           └── WEB-INF/
│               ├── web.xml
│               ├── lib/
│               │   ├── jstl-1.2.jar
│               │   └── mysql-connector-j-9.7.0.jar
│               └── views/
│                   ├── login.jsp
│                   ├── room-list.jsp
│                   ├── room-form.jsp
│                   ├── customer-rooms.jsp
│                   ├── bookings.jsp
│                   ├── error.jsp
│                   ├── header.jspf
│                   └── footer.jspf
│
├── build/                 # Generated Eclipse build output; omit from Git
└── README.md
```

## Servlet Routes

The routes below are relative to the deployed application context, normally `/HotelRoomManagement`. Mutating requests use POST and require a valid session CSRF token.

| HTTP Method | Route | Authorized User | Function |
|---|---|---|---|
| GET | / | Public | Redirect to login |
| GET | /login | Public | Display shared login |
| POST | /login | Public | Verify credentials and redirect by role |
| GET | /register | Public | Display customer registration |
| POST | /register | Public | Create customer account |
| POST | /logout | Signed-in user | Invalidate session and return to login |
| GET | /rooms | Admin | Display room inventory and filters |
| GET / POST | /rooms/add | Admin | Display form / insert room |
| GET / POST | /rooms/edit | Admin | Display selected room / update room |
| POST | /rooms/delete | Admin | Delete unbooked room |
| GET | /admin/bookings | Admin | View all reservations |
| POST | /admin/complete | Admin | Complete active reservation |
| GET | /admin/customers | Admin | View, search and filter registered customers |
| POST | /admin/customers/delete | Admin | Anonymize eligible customer account; keep reservations |
| GET | /customer/rooms | Customer | Browse room groups, including unavailable groups |
| GET | /customer/bookings | Customer | View own reservations |
| POST | /customer/book | Customer | Reserve selected quantity at a type and price |
| POST | /customer/cancel | Customer | Cancel own active reservation |

## Installation and Setup

### Prerequisites

- Windows, Linux, or another OS with Java, Tomcat, and MySQL support
- JDK 21
- Eclipse IDE for Enterprise Java and Web Developers
- Apache Tomcat 9.0.124 (Tomcat 9 runtime)
- MySQL Server 8.0 or newer
- MySQL Workbench or MySQL Command Line Client
- Web browser

### Step 1 — Obtain the project

Clone the repository after the source code has been pushed to GitHub:

```bash
git clone https://github.com/MallaPavanteja/Hotel-room-management-.git
cd Hotel-room-management-
```

Alternatively, download and extract the project ZIP. Locate the project directory containing `.project`, `.classpath`, `src` and `database`. In a Git clone these files may be at the repository root; in the supplied ZIP they are in the inner `HotelRoomManagement` folder. Import the actual Eclipse project, not an extra ZIP wrapper.

### Step 2 — Create the MySQL database

**Upgrading an existing V6 database (or compatible V4/V5 database):** do not drop the working database or re-run the sample room inserts. Back up `hotel_db`, open `database/hotel_db.sql` in MySQL Workbench, select the complete **EXISTING V6 DATABASE UPGRADE** section at the bottom, and execute only that section. It is designed to be safe to repeat, adds `users.deleted_at` and `bookings.closed_at`, and allows NULL email for anonymized accounts. It does not delete existing rows.

Verify the new columns before starting Tomcat:

```sql
USE hotel_db;
DESCRIBE users;
DESCRIBE bookings;
```

The result should include `deleted_at` and `closed_at` respectively. Old completed/cancelled bookings without known closure times use the migration time as a conservative retention start. The automatic cleanup feature remains off unless you turn it on.

For a new installation:

1. Start the MySQL server and open MySQL Workbench.
2. Connect to the local server.
3. Open `database/hotel_db.sql` and execute the **entire** script.
4. Check that the database and tables have been created.

Equivalent MySQL CLI commands after signing in:

```sql
SOURCE C:/path/to/HotelRoomManagement/database/hotel_db.sql
USE hotel_db;
SHOW TABLES;
```

Replace the example path with the actual extracted location. Use forward slashes on Windows for the SOURCE path. The expected tables on a fresh installation are `rooms`, `users`, and `bookings`.

```sql
SELECT id, room_number, room_type, price, available
FROM rooms
ORDER BY room_number;

SELECT id, name, email, role
FROM users;

SELECT id, room_number, customer_id, price, status
FROM bookings;
```

The script inserts optional sample rooms and a local demonstration administrator. It does not pre-create a customer account. It does not overwrite existing room numbers or reset an existing administrator password. Re-running it may reinsert missing sample rooms.

**Existing database caution:** `CREATE TABLE IF NOT EXISTS` does not modify an incompatible table definition. If upgrading an earlier hotel assignment whose rooms table uses `status` and lacks `id` and `available`, see the migration notes in [Troubleshooting](#troubleshooting). Back up existing data before changing a schema.

### Step 3 — Configure the JDBC connection

Open:

```text
src/main/java/com/demo/util/DBConnection.java
```

The application uses the following environment variables when present:

| Variable | Typical local value |
|---|---|
| HOTEL_DB_URL | jdbc:mysql://localhost:3306/hotel_db |
| HOTEL_DB_USER | Your MySQL user |
| HOTEL_DB_PASSWORD | Your MySQL password |

Use your actual MySQL connection settings and port. The MySQL database connection password is different from the password used to sign in to the hotel application.

For a local instance, configure the environment before starting the application server. For example, in Windows Command Prompt:

```bat
set "HOTEL_DB_URL=jdbc:mysql://localhost:3306/hotel_db"
set "HOTEL_DB_USER=YOUR_MYSQL_USER"
set "HOTEL_DB_PASSWORD=YOUR_MYSQL_PASSWORD"
```

Replace both placeholders with your own local values. Start Eclipse or standalone Tomcat in the same environment so the server process inherits them. Alternatively, configure the variables in the Tomcat launch configuration in Eclipse.

**For this GitHub-ready ZIP:** the existing `DBConnection.java` uses an empty fallback instead of a personal MySQL password. If your local MySQL account has a password, you must supply it through `HOTEL_DB_PASSWORD` before Tomcat starts. For example, use:

```java
private static final String PASSWORD = setting("HOTEL_DB_PASSWORD", "");
```

Do not publish compiled classes or WARs containing private credentials.

**In Eclipse on Windows:** open the Servers view, stop the running Tomcat server, open its launch configuration (double-click the server and use Open launch configuration), and add `HOTEL_DB_USER` and `HOTEL_DB_PASSWORD` on the Environment tab. Set the database URL too if your MySQL port or database name differs. Apply, then restart the server. Alternatively, set Windows user environment variables and fully restart Eclipse so it inherits them. Do not put the password into Git, screenshots, the README or a shared ZIP.

### Step 4 — Configure Apache Tomcat in Eclipse

1. Extract the Apache Tomcat 9.0.124 distribution.
2. Open Eclipse.
3. Go to **Window → Preferences → Java → Installed JREs** and configure JDK 21.
4. Go to **Window → Preferences → Server → Runtime Environments**.
5. Click **Add**, select **Apache Tomcat v9.0**, and click **Next**.
6. Select the extracted Tomcat installation root and JDK 21.
7. Click **Finish → Apply and Close**.

If Apache Tomcat v9.0 is already configured with the correct installation path, do not add a duplicate runtime.

### Step 5 — Import the Eclipse project

If updating an existing Eclipse workspace, stop Tomcat, back up the previously imported project, and remove its old server module/project from Eclipse without deleting files on disk. The inner project has the same name in each version; do not import the outer ZIP wrapper or both copies.

1. Choose **File → Import → General → Existing Projects into Workspace**.
2. Browse to the inner `HotelRoomManagement` folder.
3. Select the project and click **Finish**.
4. Right-click the project → **Properties → Targeted Runtimes**.
5. Select Apache Tomcat v9.0.
6. Under Project Facets, verify Java 21 and Dynamic Web Module 4.0.
7. Apply changes.

The project must appear as a Java Dynamic Web Project, not merely a general folder. If Eclipse lists two projects and the inner one says that a project with the same name already exists, remove the older workspace entry without deleting its contents, then import only the inner project.

### Step 6 — Run the application

Right-click **HotelRoomManagement → Run As → Run on Server**, select the configured Tomcat 9 server and click **Finish**.

Default application URL:

```text
http://localhost:8080/HotelRoomManagement/
```

If the Tomcat HTTP port is customized, use that port instead. For example, if the HTTP connector is configured for 9656:

```text
http://localhost:9656/HotelRoomManagement/
```

Do not run individual servlet or database utility classes as Java applications.

### Alternative — Deploy a WAR file without Eclipse

The supplied distribution includes `deploy/HotelRoomManagement.war`. To use it:

1. Complete database initialization.
2. Configure the three JDBC environment variables from Step 3.
3. Copy the WAR into the Tomcat `webapps/` directory.
4. Start Tomcat in the same configured environment using `bin\catalina.bat run` on Windows.
5. Open the application context URL.

The included WAR is a prebuilt artifact. If source code changes, rebuild it via Eclipse **File → Export → Web → WAR file**. Do not run two Tomcat instances on the same HTTP port.

Use a credential-sanitized rebuild before distributing a WAR publicly.

## Login and Demonstration

### Administrator login — local demonstration only

The database initialization script creates the following demonstration administrator for a local coursework installation:

| Field | Demo value |
|---|---|
| Email | `admin@havenhotel.local` |
| Password | `HavenAdmin@123` |

These credentials are not displayed in the application UI. They are known example credentials, not a suitable production account. Do not publicly deploy the application with the default administrator password.

### Customer registration and login

1. Open the common **Login** page.
2. Click **Create an account**.
3. Enter a name and unique email address.
4. Create and confirm a password of at least eight characters.
5. Submit registration.
6. Sign in with the newly registered email and password.

There is no hardcoded or pre-registered customer account. Customers register using their own credentials. The system routes an authenticated customer to the room availability dashboard and the local administrator to the admin inventory dashboard.

### Suggested live demonstration sequence

| Step | Demonstrate | Expected output |
|---|---|---|
| 1 | Open the application | One shared login form |
| 2 | Attempt login with a wrong password | An error message |
| 3 | Sign in as admin | Inventory statistics and all rooms |
| 4 | Add three available Single rooms at the same new nightly rate, using unique room numbers | Three new rooms in inventory |
| 5 | Add a room of the same type at a different rate, and another unavailable room | Correct inventory and availability statistics |
| 6 | Sign out, register a test customer, then sign in | Customer dashboard opens |
| 7 | Find the newly added Single group | Available count reflects matching available rooms; different rates are separate |
| 8 | Select quantity 2 | Total per night becomes twice the per-room rate |
| 9 | Confirm multi-room booking | Two individual reservations appear in My bookings |
| 10 | Return to Available rooms | Group count is reduced by two |
| 11 | Book all remaining available rooms in the selected group | Its card remains visible with Unavailable and 0 rooms available |
| 12 | Book or disable remaining availability through the appropriate authorized workflow | Global zero-inventory message appears when all rooms are unavailable |
| 13 | Cancel one own reservation | Its room is released and the group becomes bookable again |
| 14 | Sign in as admin, add or enable a matching available room, or complete an active booking | Count increases on next customer refresh |
| 15 | Open the admin Customers tab while a test account has an active booking | Customer is listed and delete icon is disabled |
| 16 | Complete or cancel the test account's remaining reservations | Delete icon becomes enabled |
| 17 | Click Delete and cancel the confirmation first | Customer remains unchanged |
| 18 | Confirm Delete on an eligible test customer | Account disappears; historical reservations show Deleted customer |
| 19 | Attempt to sign in using the deleted account | Login rejected; the email may register a new account |
| 20 | Verify MySQL records and restart the project | Room and booking state persists |

### Example demonstration narration

> Haven Hotel is a full-stack Java web application built with Servlets, JSP, JDBC and MySQL. Both users sign in on one page and are redirected according to their stored role. The administrator manages individual room records, rates and availability. The customer dashboard groups rooms with the same type and nightly rate, shows how many are available, calculates the total for the selected quantity and lets the customer make a reservation. Booking decreases the count, and when stock reaches zero the card remains visible with booking disabled. Cancellation or completion restores availability. The administrator can also view customer details and safely delete an eligible account while preserving reservations. The application demonstrates MVC, CRUD, authentication, relational database persistence, customer account management and transactional room reservations.

Create test accounts for the demonstration; avoid displaying private email addresses or passwords when recording or uploading screenshots.

## Interactive HTML Preview

The distribution also includes [HotelRoomManagement-v6-Layout.html](preview/HotelRoomManagement-v6-Layout.html), a browser-only interactive mock-up of the application's layout and workflows, including quantity selection, multi-room bookings, sold-out cards, the global zero-availability message, and an admin Customers page with sample customers and a working simulated delete icon.

To try it without running MySQL or Tomcat, download the HTML file and open it locally in a modern browser. GitHub may display its source instead of running it; download the file rather than assuming the repository link is a hosted website.

- Preview-only admin email: `admin@demo.test`
- Preview-only admin password: `AdminDemo@123`
- Customers can create their own **test** accounts inside the preview.

The preview stores simulation data in browser storage and includes fictional sample customer records. Manual deletion affects only that local simulation; no real database is touched. It does not connect to the Java backend or MySQL and is not a secure authentication system. Use fabricated test details rather than actual credentials. Reset demo restores its initial sample data.

## Screenshots for GitHub

Suggested screenshots for documenting the real application:

| Screenshot | What to capture |
|---|---|
| Shared login | Single email/password form |
| Customer registration | New-account form, without personal details |
| Admin dashboard | Room counts, room list, and management actions |
| Add/edit room | Room number, type, price, and availability fields |
| Customer dashboard | Total availability, grouped room counts and nightly rates |
| Multi-room quantity | Select two rooms and demonstrate the calculated total |
| Sold-out room card | Unavailable badge, zero available count and disabled button |
| No available rooms | Global no-availability message |
| Released room | Restored available count after cancellation or completion |
| My bookings | A customer's test reservation and status |
| Admin bookings | Reservation management and completion action |
| Admin customers | Customer name/email, booking counts and red trash icon |
| Protected customer | Disabled Delete action for an active reservation |

For a polished repository, create `docs/screenshots/` and add your own screenshots. The exported ZIP does not include these screenshot files. Once you have added them, you may embed them with Markdown such as:

```markdown
![Shared login page](docs/screenshots/login.png)
![Admin dashboard](docs/screenshots/admin-dashboard.png)
![Customer dashboard](docs/screenshots/customer-dashboard.png)
![Multi-room booking](docs/screenshots/multi-room-booking.png)
![Sold-out state](docs/screenshots/sold-out.png)
![Booking history](docs/screenshots/bookings.png)
```

Use sanitized demonstration screenshots, not screenshots exposing personal customer information or database passwords.

## Validation and Security

The current implementation includes:

- Server-side verification of email/password and the stored account role.
- Customer registration validation, unique email constraints, and password confirmation.
- PBKDF2-HMAC-SHA256 salted password hashing with 210,000 iterations in the Java backend.
- Role-restricted endpoints using a servlet authentication filter.
- Session replacement during successful login and invalidation during logout.
- 30-minute session timeout and HttpOnly session cookie configuration.
- CSRF token checking for POST operations.
- JDBC prepared statements for database access.
- Validation of room number format, supported categories, positive decimal rates, and availability.
- Transactional safeguards against conflicting active bookings, with row locking and a unique database key.
- Server-side validation of positive booking quantity, supported room type, and matching available nightly rate; insufficient inventory rejects the full request.
- Booking ownership checks for customer-specific operations.
- Deleted-account session verification on protected requests.
- Customer deletion checks both server-side role and CSRF token and refuses active bookings or administrator accounts.
- Customer summaries use the existing User model without retrieving or exposing password hashes.
- Personal database password removed from source and regenerated artifacts; provide privately through the environment.
- JSP views under `WEB-INF`, accessed through controllers rather than directly.

These measures demonstrate important application-security concepts; they do not constitute a production security audit. For real deployment, use HTTPS, a least-privilege MySQL account, secure cookie settings, private credential management, rate limiting, a safe administrator provisioning/password-change process, backups, and thorough security testing.

## Testing and Verification

### Manual test checklist

| Test Case | Expected Result |
|---|---|
| Valid admin login | Admin dashboard opens |
| Valid registered customer login | Customer dashboard opens |
| Incorrect password or nonexistent account | Login is rejected |
| Duplicate email registration | Registration is rejected |
| Password confirmation mismatch | Registration is rejected |
| Add unique room | Room appears in inventory |
| Duplicate room number | Room creation is rejected |
| Zero or invalid room price | Validation error is displayed |
| Update room details | New values appear in inventory |
| Delete an unbooked room | Room disappears from inventory |
| Add an available room with an existing type and rate | Matching group count increases on refresh |
| Add an unavailable room | Available count does not increase |
| Add the same room type at a different nightly rate | A separate price group appears |
| Select valid room quantity | Total per night equals rate × quantity |
| Book two rooms in the same group | Two BOOKED records; available count decreases by two |
| Request a quantity greater than current availability | Entire request is rejected; no partial booking |
| Book the final available room of a group | Card stays visible, Unavailable and zero count are displayed, controls disabled |
| All rooms unavailable | Global no-availability message; no active booking buttons |
| No room records exist | Zero count / no-room-inventory message |
| Cancel or complete a booking in a sold-out group | Group becomes available on refresh |
| Try reserving an already unavailable group | Server rejects the request |
| Mark actively booked room available or delete it | Operation is rejected |
| Cancel own active booking | Status becomes CANCELLED; room is released |
| Complete booking as admin | Status becomes COMPLETED; room is released |
| Access admin URL as customer | Access is denied |
| Access another customer's booking | Unauthorized operation is rejected |
| Logout | Session ends and common login reappears |
| Open admin Customers tab | Registered customers listed with booking counts |
| Search by name/email or filter active/eligible | Correct rows displayed |
| Try delete while booking is active | Disabled UI; forged POST rejected |
| Delete eligible customer | Personal details removed; former account can't log in |
| Check admin bookings after deleting customer | History remains; name appears as Deleted customer |
| Delete admin through customer route | Rejected |
| Submit invalid CSRF token or use customer role | Rejected |
| Register again with deleted email | New customer ID created |
| Automatic cleanup setting disabled | No scheduled account deletions |
| Enable automatic cleanup in disposable database and test closure age | Only eligible expired accounts removed, no active reservations touched |
| Restart server | Verify persisted records remain in MySQL |

### Verification status

The updated V6 source compiled against the Servlet API bundled with Apache Tomcat 9.0.124. The original and updated ZIP were compared path-for-path: both contain 74 files with no additions or removals. The production WAR was regenerated from the updated source and dependencies.

The original V6 integration checks covered room CRUD, multiple-room booking, availability counts, sold-out cards and reservation release. The updated integration checks exercised actual Servlet/JSP responses on Tomcat using a **temporary in-memory test DAO**, and confirmed customer listing/search, denial of customer access to admin routes, CSRF validation, protection of active customer reservations, customer deletion, retained booking history, rejected old sessions and email re-registration. The HTML preview was checked in a simulated DOM. Temporary test classes are not part of the shipped project or production WAR.

Full live MySQL migrations, locking/concurrency, persistence and one-month scheduled cleanup were not tested in the development environment. Perform the manual checks on a disposable local test database, then deploy to your intended database after taking a backup. Do not claim scheduled deletion or live database tests have passed until they are actually run.

## Troubleshooting

| Symptom | Likely Cause | Suggested Resolution |
|---|---|---|
| HTTP 404 | Incorrect context path, port or deployment | Check Tomcat server status, configured HTTP port and project context |
| HTTP 503 / Database unavailable | MySQL stopped, invalid credentials or incomplete schema | Start MySQL, check JDBC settings, execute SQL setup, inspect Eclipse Console |
| Access denied for MySQL user | Incorrect database username/password or missing privileges | Configure valid local DB credentials and privileges |
| Unknown column deleted_at or closed_at | Existing V6 schema has not been upgraded | Back up database and execute only the marked upgrade section in hotel_db.sql |
| Unknown column available | Incompatible older rooms schema | Back up and migrate the legacy room table |
| Foreign key error: missing rooms.id | Older rooms schema without the new primary key | Migrate rooms before running the complete setup |
| Invalid admin credentials | Seed missing or existing administrator has a different password | Check the users table and local admin account; SQL re-run does not reset it |
| javax.servlet cannot be resolved | Wrong or missing server runtime | Set Apache Tomcat v9.0 as the targeted runtime, not Tomcat 10+ |
| Targeted Runtimes is missing | Outer folder was imported rather than inner Eclipse project | Import the folder containing the .project and .classpath files |
| HTTP 403 | Wrong role, expired session or invalid POST token | Log in again using the appropriate account |
| Email and password appear after logout | Browser password-manager autofill | Remove the saved login for the localhost site if blank fields are preferred |
| Port already in use | Another process is using the HTTP port | Stop the other server or change the Tomcat HTTP port |
| Still seeing the old customer dashboard | Old project deployed or cached assets | Stop server, confirm V6 is deployed, clean/publish Tomcat in Eclipse, hard-refresh browser |
| Count did not change after admin added a room | Customer page is stale or new room was unavailable or differently priced | Refresh availability; check room type, rate and availability in admin dashboard |
| Booking reports insufficient availability | Another request changed inventory since page load | Return to Available rooms and choose a valid quantity |
| Room card shows 0 rooms available | All matching physical rooms unavailable | Expected V6 behavior; cancel/complete eligible booking or add/enable a room as admin |
| Customer Delete is disabled | Account still has an active reservation | Complete or cancel the booking; refresh Customers |
| Automatic deletion date not shown | Optional scheduler disabled | Expected by default; enable HOTEL_CUSTOMER_AUTO_CLEANUP=true only if approved |
| Deleted customer still has booking history | History preserved by design | Review retained anonymized booking; do not remove historical bookings |

### Upgrade an older rooms schema without losing room records

If an older version has the columns `room_number`, `room_type`, `price`, and `status` but does not have `id` or `available`, first make a MySQL backup and inspect:

```sql
USE hotel_db;
SHOW TABLES;
DESCRIBE rooms;
```

If this is exactly the legacy schema and the new bookings table has not yet been created, the old room data can be preserved by renaming the existing table, creating the new schema, and copying compatible records.

Run the following **once**, only after confirming that `rooms_legacy_backup` does not already exist and that there are no existing dependent bookings to migrate:

```sql
RENAME TABLE rooms TO rooms_legacy_backup;

CREATE TABLE rooms (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(15) NOT NULL UNIQUE,
    room_type ENUM('Single','Double','Deluxe','Suite') NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_room_price CHECK (price > 0),
    CONSTRAINT chk_room_available CHECK (available IN (0,1))
);

INSERT INTO rooms (room_number, room_type, price, available)
SELECT room_number, room_type, price,
       CASE WHEN status = 'Available' THEN TRUE ELSE FALSE END
FROM rooms_legacy_backup;
```

Verify the migrated rows. If a row fails validation, inspect and correct it without deleting the backup. Then execute the complete `database/hotel_db.sql` script again to initialize the missing tables and local administrator. The existing room numbers will not be overwritten, and optional missing sample rooms may be added.

Do not run this migration against an already working V4, V5 or V6 database; it is only for the incompatible legacy schema.

## Publishing to GitHub

1. Open the [Hotel Room Management GitHub repository](https://github.com/MallaPavanteja/Hotel-room-management-).
2. Before uploading, remove real database credentials from source files, generated classes and WAR files. If a password was previously published, rotate it.
3. Replace the existing short README with this file at the repository root, alongside `src`, `database`, `.project`, and `.classpath`.
4. Preserve Eclipse project metadata and required libraries.
5. Exclude generated outputs, workspace metadata, local secret files, and database backups containing private user data.

Suggested `.gitignore`:

```gitignore
# Generated or local workspace artifacts
build/
bin/
.metadata/
*.class
*.war

# Local secrets and temporary configuration
.env
.env.*
*.log
*.bak
```

The supplied Eclipse ZIP contains generated `build/` files and a WAR; neither is required for source control. If keeping the prebuilt WAR as a GitHub Release, publish only a freshly rebuilt, credential-sanitized artifact. Third-party JARs should be distributed only with their applicable license and notices.

From the project root, initialize Git if it is not already initialized:

```bash
git init
git add .
git status
git commit -m "Haven Hotel V6: customer management and reservations"
git branch -M main
git remote add origin https://github.com/MallaPavanteja/Hotel-room-management-.git
git push -u origin main
```

Inspect `git status` and the files staged for commit before pushing. If the repository is already initialized, do not reinitialize it. If `origin` already exists, check `git remote -v`; if needed, use:

```bash
git remote set-url origin https://github.com/MallaPavanteja/Hotel-room-management-.git
```

If Git rejects the first push because the remote already has a README or other commits, fetch and reconcile the existing history before pushing. For an independently initialized repository with a remote `main` branch:

```bash
git pull origin main --no-rebase --allow-unrelated-histories
# Resolve any merge conflicts, then commit if required.
git push -u origin main
```

For later updates, including replacement of this README, run from the repository root:

```bash
git add README.md
git commit -m "Update project documentation"
git push
```

Avoid force-pushing over existing work.

**Important:** this ZIP removes the personal MySQL password fallback from `DBConnection.java` and regenerates the class files/WAR. Use your private database credentials in the environment. Before committing, review your working tree for secrets; do not upload generated classes or WARs as ordinary source files. If a real password was ever committed, rotate it. Never include real customer data or personal account screenshots.

GitHub hosts the source code and documentation. The Java Servlet/JSP backend requires a running Tomcat server and MySQL, so a GitHub repository or standard GitHub Pages deployment alone does not host the working backend. The separate HTML preview remains a simulation.

No software license is declared in the supplied archive. Choose a suitable license only if you have the right to release the project and its included dependencies under those terms.

## Limitations and Future Enhancements

### Current scope

- Immediate, exclusive room reservations rather than arrival/departure date scheduling.
- Prices are nightly rates in INR; no payment transaction or invoice generation.
- Customer self-registration; no public administrator registration.
- No mobile-number field, no forgot-password feature, and no additional source files.
- Manual customer deletion is limited to accounts without active reservations. Optional automatic cleanup is disabled unless explicitly configured.
- No email verification, email notifications, SMS, password recovery or in-application administrator password changes.
- Local coursework deployment; no production hosting or production security certification.

### Possible future improvements

1. Introduce check-in and check-out dates with availability calendars.
2. Add guest counts and detailed room information.
3. Implement secure payment gateway integration and receipts.
4. Add email verification, booking confirmation notifications and password recovery.
5. Provide reports and occupancy analytics for hotel staff.
6. Add role-based administrator account management.
7. Improve database connection pooling and performance.
8. Create automated integration tests and continuous integration.
9. Add audit logging and production deployment configuration.

## Version History

| Version | Main change |
|---|---|
| V4 | Unified login and customer self-registration; admin room CRUD; individual room booking and cancellation/completion |
| V5 | Grouped room cards, available counts, quantity selection, nightly total and atomic multi-room booking |
| V6 | Keep zero-availability groups visible, disable booking controls, show the global no-availability message, and refresh stylesheet version |
| Updated V6 | Admin customer management, eligible-account deletion, booking history preservation, optional one-month cleanup, no new files |

## Project Review and Viva

| Question | Answer |
|---|---|
| What is the project purpose? | Manage room inventory, availability, reservations and registered customer details in one web application. |
| Which stack is used? | Java, Servlets, JSP/JSTL, JDBC, MySQL, HTML, CSS, JavaScript, Eclipse and Tomcat 9. |
| Why use MVC? | Separates dynamic JSP presentation, Servlet request handling and Java models/business logic. |
| Why DAO? | Keeps SQL and persistence in data access classes rather than view/controller code. |
| Why no Maven? | The Eclipse Dynamic Web Project uses existing JARs in WEB-INF/lib. |
| How does admin login differ? | Same login page; the verified database role determines authorization and redirect. |
| What does JDBC connect? | Java to MySQL via Connector/J. |
| How is room availability calculated? | From matching physical room records grouped by room type and exact price. |
| Why a transaction for multiple rooms? | All selected rooms are booked together or none are booked if validation fails. |
| How is double-booking prevented? | Row locks, active reservation checks and a unique active_room_id constraint. Live concurrency still needs local verification. |
| How does customer deletion preserve history? | Anonymizes the users row while retaining its original ID and foreign-key-linked reservations. |
| Why can't active customers be deleted? | Protects ongoing reservation ownership and consistency. |
| Which existing JSP displays customer details? | bookings.jsp, using a conditional customer-management view. |
| Is a new Java class needed? | No; the existing BookingServlet, User, UserDao and UserDaoImpl implement the new feature. |
| What are the extra database columns? | users.deleted_at and bookings.closed_at; no new tables. |
| Is automatic deletion enabled by default? | No. It is an opt-in environment setting; manual deletion is always available to admin. |
| How do you add the update to an older database? | Back up first and execute only the marked upgrade section in hotel_db.sql. |
| Can GitHub Pages host the full app? | No. Servlets and JSP require Tomcat and MySQL; the separate HTML file is a simulation. |

## Conclusion

Haven Hotel Room Management System demonstrates the complete workflow of a database-driven Java web application. It combines a shared login, customer registration, role-based administration, room CRUD operations, booking management, input validation, and persistent database storage.

The V6 version extends that workflow with type-and-rate inventory grouping, quantity-based reservations, automatic price totals, database-derived room counts, persistent sold-out cards, clearly disabled booking controls and administrator customer management with protected deletion. It provides practical experience with Servlets, JSP, JSTL, JDBC, MySQL, MVC architecture, JavaScript and Apache Tomcat deployment while offering an organized interface for both administrators and customers.

---
