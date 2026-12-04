# SakayTayo-
# Campus Carpool Matching and Reservation System

## Project Description

A Java-based website designed to make commuting more convenient and affordable for university students. It provides a platform where students can connect with fellow students traveling along similar routes and destinations, allowing them to share available vehicle seats and transportation expenses. The system features ride posting, carpool matching, seat reservations, and a cost-sharing calculator to simplify transportation arrangements. By promoting ride-sharing, the project aims to reduce students' commuting expenses, maximize vehicle occupancy, and help minimize traffic congestion around the university.

## Problem Being Addressed

Many college students commute daily to university, with some coming from nearby communities, whilst others come from distant municipalities. Students who live far from their universities often face longer travel times, higher transportation expenses, and limited commuting options. Meanwhile, many students who have access to private vehicles travel alone, leaving several passenger seats unoccupied despite other students potentially traveling along the same routes. Specifically, these situations contribute to the following problems such as:

1. **High Transportation Expenses:** Students who use public transportation often have to pay higher fares, ranging from 30 to 50 pesos or higher, depending on where they are coming from. On the other hand, students who drive private cars shoulder the high costs of fuel, parking fees, and other transportation expenses on their own. Both situations create a significant financial burden for students who have to travel to campus and attend classes regularly.

2. **Increased Traffic Congestion:** Having multiple students travel separately using private vehicles increases the number of vehicles on the road, contributing to traffic congestion, particularly during peak school hours and along major roads leading to the university.

3. **Underutilized Vehicle Capacity:** Many private vehicles travel with vacant passenger seats that could otherwise accommodate students heading toward the same destination or passing through similar routes.

## Project Objectives

Campus Carpool Matching and Reservation System will provide a convenient and affordable transportation solution by connecting students. Specifically, this project aims to:

1. Develop a platform where students can find and connect with carpool partners.
2. Allow student drivers to post available rides and passengers to reserve seats based on their preferred routes and schedules.
3. Match students traveling along similar routes, including those coming from distant municipalities.
4. Provide a cost-sharing calculator to help distribute transportation expenses among passengers.
5. Encourage ride-sharing to reduce commuting costs, maximize vehicle capacity, and help minimize traffic congestion.

## Target Users

Campus Carpool Matching and Reservation System is intended for college students who regularly commute, particularly those who travel from both nearby and distant places. Specifically, this system is intended to:

1. **Student Drivers** – Students who own or have access to private vehicles and are willing to offer available seats to fellow students.
2. **Student Passengers** – Students who are looking for affordable and convenient transportation by sharing rides with others traveling along similar routes.

## Main Features

The main features of the Campus Carpool Matching and Reservation System are:

1. **Student Registration and Login** – Allows students to create accounts and securely access the website.
2. **Ride Posting/Finding** – Allows student drivers to post available rides with details such as departure location, destination, date, time, and available seats.
3. **Carpool Matching** – Matches students based on similar routes, destinations, and travel schedules.
4. **Ride Reservation** – Enables student passengers to search for available rides and reserve seats.
5. **Available Seat Management** – Automatically updates the number of available seats after reservations or cancellations.
6. **Cost-Sharing Calculator** – Estimates and divides transportation expenses among passengers.
7. **Ride History** – Allows users to view their previous and upcoming carpool reservations.
   
## Technologies Used

| Technology | Use |
|---|---|
| Java | Main application: classes, business rules, and the planned server (see Future Improvements) |
| HTML, CSS | Pages and styling of the current working prototype |
| JavaScript | Behavior of the current prototype (accounts, ride matching, reservations, cost sharing) |
| Browser `localStorage` | Temporary data storage in the prototype |
| Git and GitHub | Version control and project hosting |

## Team Members and Roles

| Member | Role | GitHub |
|---|---|---|
| Asuar, Jhoe Maven C. | Website Development, Design, Programming, Documentation, README and Repository Management | [@Maven-444](https://github.com/Maven-444) |
| Contreras, Zarren E. | Website Development, Design, Programming, Documentation, README and Repository Management | [@contreraszarren-design](https://github.com/contreraszarren-design) |
| Maula, Asheara Jamelle | Website Development, Design, Programming, Documentation, README and Repository Management | [@Ashearaaa](https://github.com/Ashearaaa) |
## OOP Concepts Demonstrated

These are the concepts the Java version of the project is designed to demonstrate.

| OOP Concept | How It Is Used |
|---|---|
| Classes and Objects | User, Driver, Passenger, Ride, Reservation, RideMatcher, and FareCalculator. Each account, posted ride, and seat request is an object. |
| Methods | Each class holds its own behavior, for example `Ride.seatsLeft()`, `Reservation.approve()`, `RideMatcher.score()`, and `FareCalculator.perRider()`. |
| Encapsulation | Fields are private with getters and setters. A Ride's seats and passengers change only through methods that check the rules, so a ride is never over-booked. Passwords are stored only as hashes. |
| Inheritance | Driver and Passenger extend the abstract class User and share its name, email, contact number, and password. |
| Polymorphism | Driver and Passenger override `getRole()` and `getDashboardMenu()` so each role sees the right menu. |
| Abstraction | User is abstract and cannot be created on its own. |
| Exception Handling | Custom exceptions such as `InvalidLocationException` and `RideFullException`, and `try-catch` for number input and file reading. |
| Arrays/Data Handling | Rides, users, and reservations are kept in `ArrayList` collections, and the service area is a fixed array of allowed places. |

## Instructions for Running the Program

SakayTayo! has a Java back end that serves the website, so the site must be opened through the running server. Double-clicking the HTML files will not work.

### 1. Requirements

- **Java JDK 17 or newer.** It must be the JDK, not just the JRE. Check with:
  ```
  java -version
  javac -version
  ```
  Both should report version 17 or higher. If not, download Temurin (JDK 17 or 21) from https://adoptium.net.
- **A web browser** such as Chrome, Edge, or Firefox.
- Nothing else is needed: no Maven, no database, and no extra downloads. The Gson library is already included at `backend/lib/gson.jar`.

### 2. Get the project

1. Download the repository as a ZIP from GitHub (**Code > Download ZIP**), or clone it:
   ```
   git clone https://github.com/contreraszarren-design/SakayTayo-.git
   ```
2. **Extract the ZIP** to a normal folder. Do not run the project from inside the ZIP file.

### 3. Start the server

**Windows**
1. Open the project folder.
2. Double-click `run.bat`.

**macOS / Linux**
1. Open a terminal in the project folder.
2. Run:
   ```
   sh run.sh
   ```

Either script compiles the Java code and starts the server. Wait until you see:

```
SakayTayo! is running. Open http://localhost:8080 in your browser.
```

Keep this window open while you use the website.

### 4. Open the website

Go to **http://localhost:8080** in your browser. On the landing page, click **I'm a passenger** or **I'm a driver** and sign up.

### 5. Try it with ready-made accounts (optional)

Open **http://localhost:8080/sakaytayotest.html**. It provides a demo driver and passenger with one pending seat request, so you can test the full flow without signing up.

| Role | Email | Password |
|---|---|---|
| Driver (Maven Asuar) | `mavenasuar13@gmail.com` | `Trishaganda` |
| Passenger (Zarren Contreras) | `contreraszarren@gmail.com` | `MAMAMOBLUERENE` |
| Passenger (Maria Cantavieja) | `trishaasa49@gmail.com` | `Mavenpogi` |

### 6. Stop the server

Press `Ctrl+C` in the terminal, or close the `run.bat` window. Saved accounts, rides, and reservations are kept, but everyone is logged out on the next start.

### Running manually (alternative)

Run these from the project folder if you prefer not to use the scripts.

**macOS / Linux**
```
mkdir -p out
javac -encoding UTF-8 -cp backend/lib/gson.jar -d out $(find backend/src -name "*.java")
java -cp "out:backend/lib/gson.jar" sakaytayo.Main
```

**Windows (Command Prompt)**
```
mkdir out
dir /s /b backend\src\*.java > sources.txt
javac -encoding UTF-8 -cp backend\lib\gson.jar -d out @sources.txt
java -cp "out;backend\lib\gson.jar" sakaytayo.Main
```

### Troubleshooting

| Problem | Fix |
|---|---|
| `javac` is not recognized | The JDK is not installed or not on your PATH. Install JDK 17 or newer, then reopen the terminal and check `javac -version`. |
| "Compile failed" | Confirm the Java version is 17 or newer and that you extracted the ZIP first. |
| Port 8080 is already in use | Start on another port, for example `java -cp "out:backend/lib/gson.jar" sakaytayo.Main 9090` (use `;` instead of `:` on Windows), then open http://localhost:9090. |
| The page loads but nothing works, or shows errors | You probably opened the HTML file directly. Use `http://localhost:8080` instead. |
| Want a clean start | Stop the server and delete `data/db.json`. It is recreated on the next run. |
| Other devices on the same network | Open `http://<your-computer-IP>:8080` from the other device. Your firewall may need to allow Java. |

Saved data lives in `data/db.json`, and the server must be restarted for code changes to take effect.
## Sample Screenshots

| Screen | Screenshot |
|---|---|
| Landing page | <img width="1917" height="861" alt="image" src="https://github.com/user-attachments/assets/832b2481-8d48-43bf-b99e-827716b551d1" />
 |
| Passenger sign-up | <img width="1891" height="863" alt="image" src="https://github.com/user-attachments/assets/84c54be3-84f6-41d7-ae62-17a72ef1b1df" />
 |
| Driver verification | <img width="1895" height="865" alt="image" src="https://github.com/user-attachments/assets/4e5d8ee9-334f-4006-8fe0-3f2ae345a239" />
 |
| Find a ride with fare | <img width="1887" height="863" alt="image" src="https://github.com/user-attachments/assets/4d9ac2de-a28d-44fa-b213-1b463e88e485" />
 |
| Driver dashboard | <img width="1907" height="853" alt="image" src="https://github.com/user-attachments/assets/96b93a6a-d8c6-44d6-8bc0-35aad77282e0" />
` |

## Known Limitations
- The application does not provide real-time GPS tracking or a live map showing a vehicle's location.
- The application does not process online payments. It displays an estimated fare, and payment arrangements are handled directly by the driver and passenger.
- Fare estimates are based on a predefined table for supported stops. They do not account for live traffic, changing fuel prices, toll fees, or other real-time travel costs.
- The fare calculator supports the listed stops between Batangas State University – Alangilan Campus and selected locations in Lipa, San Jose, and Batangas City. It does not calculate fares for every possible route.
- The system does not include an in-app chat feature or push-notification service. Users must check the application for reservation updates.
- Driver and student identification details are collected and validated for required fields, but the system does not independently authenticate documents with an issuing institution or government agency.
- There is no separate administrator dashboard or manual administrator approval workflow for driver applications. A driver account is marked verified after the submitted profile passes the application's field validation.
- Persistent data is stored in a JSON file on the machine running the Java server. It is not a cloud-hosted database with centralized administration, automated backups, or managed multi-server synchronization.
- Login sessions are kept in server memory. Restarting the Java server ends active sessions, although the saved account, ride, and reservation data remain in the JSON file.
- The project includes a test endpoint and a test page for demonstration. The test reset function replaces ride and reservation data; this testing functionality should be disabled or removed before public deployment.
- The application requires Java JDK 17 or newer to compile and run the backend, and users must access the website through the running server rather than opening the HTML files directly.
- The users cannot edit their personal information, such as the contact number, name, or email address once they created an account.

## Future Improvements

**Communication and safety**
- Add notifications (in-app, email, or SMS) for reservation approvals, declines, and cancellations, and an in-app chat between drivers and passengers.
- Add driver and passenger ratings and reviews, plus a report/block feature for safer carpooling.
- Add an administrator dashboard to review and approve driver applications, replacing the current automatic field-validation check, with real verification of student IDs and driver's licenses.
- Add an emergency contact and a "share my trip" option so friends or family can follow a ride.

**Rides and routes**
- Add live location tracking and route maps showing pickup points and the vehicle's position.
- Add more campuses, areas, and stops beyond Alangilan, Lipa, San Jose, and Batangas City, with a fare table that can be updated from one place instead of two files.
- Improve carpool matching with flexible pickup points, route-based matching, and recurring weekly rides for regular class schedules.
- Add ride search filters such as date, time, price, and seats available.

**Payments and fares**
- Add online payment options such as GCash, Maya, and other e-wallets.
- Make fare estimates account for fuel price changes, tolls, and traffic.

**Accounts and usability**
- Let users edit their profile (name, contact number, and email) after signing up, and add a "forgot password" option.
- Add email or school-account verification at sign-up.
- Build a mobile-friendly or mobile app version of the website.

**Technical**
- Move storage from a JSON file to a real database (such as MySQL or PostgreSQL) with backups.
- Keep login sessions in a database so users stay logged in after a server restart.
- Remove the test endpoint and test page before public deployment, and host the site online so it no longer has to run on one local machine.
- Add automated tests for the ride, reservation, and fare logic.

## Project Contributors

| Contributor | Contribution |
|---|---|
| Asuar, Jhoe Maven C. | Built the SakayTayo! website and designed how its pages look. Wrote and organized the code behind the features, helped prepare the project documentation, and took part in setting up the README and the GitHub repository ([`@Maven-444`](https://github.com/Maven-444)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=Maven-444)). |
| Contreras, Zarren E. | Developed the website together with the team and shaped its overall design. Handled coding tasks, contributed to the written documentation, and helped prepare the README while keeping the repository organized on GitHub ([`@contreraszarren-design`](https://github.com/contreraszarren-design)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=contreraszarren-design)). |
| Maula, Asheara Jamelle | Helped create the website and worked on the design of its pages. Took part in writing the code, drafted and reviewed the documentation, and helped put together the README and the project repository ([`@Ashearaaa`](https://github.com/Ashearaaa)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=Ashearaaa)). |
