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




## Sample Screenshots
( sample ss dito)

| Screen | Screenshot |
|---|---|
| Landing page | `screenshots/landing-page.png` |
| Passenger sign-up | `screenshots/passenger-signup.png` |
| Driver verification | `screenshots/driver-verification.png` |
| Find a ride with fare | `screenshots/find-a-ride.png` |
| Driver dashboard | `screenshots/driver-dashboard.png` |

## Known Limitations

- No real-time GPS tracking or live map.
- No online payment. The app only shows the fare to share, and riders pay the driver in person.
- The fare is an estimate from a fixed distance table, not from live traffic, fuel prices, or tolls.
- Only Lipa, San Jose, and Batangas City are covered.
- No in-app chat or notifications.
- No student profile management. Users cannot edit their personal information or transportation preferences after signing up.
- Driver license and student ID checks are not automatic, and there is no admin page for approving drivers.
- Data is stored locally on one device, not in a shared online database.

## Future Improvements

- Add notifications and in-app chat between drivers and passengers.
- Add live location and route maps.
- Add online payment options such as e-wallets.
- Add more areas and campuses.
- Add driver and passenger ratings for safety.

## Project Contributors

| Contributor | Contribution |
|---|---|
| Asuar, Jhoe Maven C. | Built the SakayTayo! website and designed how its pages look. Wrote and organized the code behind the features, helped prepare the project documentation, and took part in setting up the README and the GitHub repository ([`@Maven-444`](https://github.com/Maven-444)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=Maven-444)). |
| Contreras, Zarren E. | Developed the website together with the team and shaped its overall design. Handled coding tasks, contributed to the written documentation, and helped prepare the README while keeping the repository organized on GitHub ([`@contreraszarren-design`](https://github.com/contreraszarren-design)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=contreraszarren-design)). |
| Maula, Asheara Jamelle | Helped create the website and worked on the design of its pages. Took part in writing the code, drafted and reviewed the documentation, and helped put together the README and the project repository ([`@Ashearaaa`](https://github.com/Ashearaaa)/[commits](https://github.com/contreraszarren-design/SakayTayo-/commits?author=Ashearaaa)). |
