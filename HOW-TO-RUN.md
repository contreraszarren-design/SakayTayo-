# SakayTayo! (front end + Java back end)

Open the website, create accounts, post rides, reserve seats. The front end is your original
design. The new Java back end now stores everything (accounts, rides, reservations) in a file
instead of the browser's localStorage, so it works across browsers and devices on your network.

## 1. What you need

- **Java JDK 17 or newer** (the JDK, not just the JRE). Check with `java -version` and `javac -version`.
  Download: https://adoptium.net (Temurin 21 is fine).
- Any browser. Nothing else: no Maven, no database, no downloads (the Gson jar is already in `backend/lib`).

## 2. Run it

**Windows:** double-click `run.bat`.
**Mac / Linux:** open a terminal in this folder and run `sh run.sh`.

Wait for: `SakayTayo! is running. Open http://localhost:8080 in your browser.`
Then open **http://localhost:8080** in your browser. Stop the server with `Ctrl+C` (or close the window).

Important: open the site through `http://localhost:8080`. Double-clicking the HTML files will NOT work,
because the pages need to talk to the server.

Port 8080 busy? Run `java -cp "out:backend/lib/gson.jar" sakaytayo.Main 9090` (use `;` instead of `:` on Windows)
and open http://localhost:9090.

## 3. Try it quickly

Open **http://localhost:8080/sakaytayotest.html**. It has a ready-made driver (Diego) and rider (Bianca)
with one pending seat request. Click a button to log in as either one.

Test logins: `diego.driver@gmail.com` / `TestDriver123`, `bianca.rider@gmail.com` / `TestRider123`.

Or do it for real: on the home page click "I'm a passenger" or "I'm a driver" and sign up.

## 4. Folder map

```
SakayTayo/
  run.bat, run.sh        start everything
  frontend/              your website (HTML/CSS/JS). The back end serves these files.
  backend/
    lib/gson.jar         library that reads/writes JSON
    src/sakaytayo/
      Main.java          starts the server and connects the objects
      model/             Account, Ride, Reservation, Profile (+ Passenger/Driver), Vehicle...
      repo/              Database (data/db.json) + Repository classes
      service/           the rules: AccountService, RideService, ReservationService, FareTable
      web/               the endpoints (handlers) the front end calls
      util/              Validators, PasswordHasher, ApiException
  data/db.json           created on first run. Delete it to start fresh.
```

How a click travels: **page JS -> fetch("/api/...") -> web handler -> service (rules) -> repository -> db.json**.

## 5. The 4 pillars of OOP, and where they are

| Pillar | Where | What it looks like |
|---|---|---|
| **Encapsulation** | `Account`, `Ride`, `Reservation` | Fields are `private`. The password hash is never exposed (only `checkPassword()`). Seats only change through `Ride.changeSeats()`, which enforces 1 to 8 seats and never goes below seats taken. Status only changes through `approve()/decline()/cancel()`. |
| **Inheritance** | `PassengerProfile` and `DriverProfile` extend `Profile`; `AccountRepository`, `RideRepository`, `ReservationRepository` extend `Repository<T>`; every handler extends `BaseHandler`; `GasCar`/`DieselCar` extend `Vehicle` | Shared code is written once in the parent. |
| **Polymorphism** | `profile.validate()` (each role has its own rules); `vehicle.fuel()` (gas vs diesel decides the fare); `Validator.isValid()` (name, email, phone, password rules in one loop); each handler's `respond()` | Same method call, different behavior depending on the object. |
| **Abstraction** | `Profile`, `Vehicle`, `Repository<T>`, `BaseHandler` are `abstract`; `Validator` is an `interface` | They define *what* must be done; the children decide *how*. |

## 6. API (what the front end calls)

| Endpoint | Does |
|---|---|
| `GET /api/auth/session` | Who is logged in? |
| `POST /api/auth/register` `login` `role` `logout` | Sign up / log in / continue as passenger or driver / log out |
| `PUT /api/account` | Save name, phone, driver form draft |
| `POST /api/account/verify-driver` | Finish driver verification (creates the driver's ride) |
| `GET /api/rides`, `POST /api/rides` | List rides / post a ride |
| `POST /api/rides/{id}/seats`, `/toggle`, `/remove-booked` | Driver manages seats |
| `GET /api/reservations`, `POST /api/reservations` | See / request a seat |
| `POST /api/reservations/{id}/approve`, `/decline`, `/cancel` | Approve, decline, cancel |

## 7. What changed in the front end

The design (HTML/CSS) is untouched. Only the JavaScript that used localStorage now calls the server:

- `sakaytayoauth.js` and `sakaytayodata.js`: rewritten to call the API (same function names the pages already used).
- `sakaytayorides.js`, `sakaytayodriverdash.js`, `sakaytayolandingpage.js`, `passengeraccount.js`, `driververification.js`, `sakaytayotest.js`: each button now sends its change to the server and then reloads the data.
- `sakaytayorides.html`, `sakaytayodriverdash.html`: the small "who may see this page" script in the `<head>` now asks the server.
- `sakaytayotest.html`: removed two script includes it no longer needs.

## 8. Things to know

- Passwords are salted and hashed (PBKDF2), never stored as plain text.
- Logins are kept in memory, so restarting the server logs everyone out (accounts and rides are kept).
- Typed-but-unsent sign-up forms are still remembered in the browser; once an account exists, the driver form draft is saved on the server.
- The fare table exists twice on purpose: `frontend/sakaytayofare.js` (to show prices) and `FareTable.java` (the server's own check). If you change a fare, change both.
- `TestHandler.java` powers the test page. Delete it (and its line in `Main.java`) before a real launch; its reset button wipes all rides and reservations.
- `sakaytayoauthdp.js` is an old leftover used only by two pages that immediately redirect; I left it alone.
