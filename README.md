# Hotel Room Booking & Guest Management System

A Java desktop application for running the front desk of a small hotel: managing rooms, registering guests, taking bookings, and checking guests in and out. It is built with Java Swing and plain Java collections, with no external libraries.

**Group 13 — academic group project (Object-Oriented Programming in Java)**

---

## 1. Aim of the Project

The project brief was:

> **Hotel Room Booking & Guest Management System**
> OOP Focus: Object state management (Available, Booked, Maintenance) and date validation using Java's time API.

Our aim is to show these two ideas working in a real, usable program:

1. **Object state management.** Every room is an object that is always in exactly one state: `AVAILABLE`, `BOOKED`, or `MAINTENANCE`. The program moves a room between these states as things happen in the hotel (a guest checks in, a guest checks out, a room is taken out of service), and the room object itself refuses any change that does not make sense, such as going under maintenance while a guest is staying in it. Bookings have their own states and guard them in the same way.
2. **Date validation with Java's time API.** Every booking uses `java.time.LocalDate`. The program rejects dates that are badly typed, in the past, in the wrong order, longer than the maximum stay, or that clash with another booking for the same room, and it names the exact problem each time.

Beyond the brief, we also wanted the program to be something a receptionist could actually use, so it has a graphical interface, a live dashboard, and clear error messages instead of crashes.

### Objectives

- Model the hotel with classes that each have one clear job (`Room`, `Guest`, `Booking`, `Hotel`, `BookingManager`).
- Represent states and room types with enums instead of loose strings, so an invalid value cannot exist.
- Keep the rules (the "business logic") out of the screens, so they can be tested without opening the window.
- Validate all user input and explain what went wrong in plain language.

---

## 2. Features

### Dashboard
A live overview of the hotel:

- Total Rooms
- Available Today (rooms not under maintenance, not occupied, and not reserved for today)
- Registered Guests
- Total Bookings, Confirmed Bookings, Cancelled Bookings
- Total Booking Value in Naira (cancelled bookings are not counted; a guest who leaves early is counted for the nights actually stayed)

### Room Management
- Add a room with a number, a type (Single, Double, Deluxe, Suite) and a nightly rate.
- Duplicate room numbers are rejected.
- Room numbers may only contain letters, digits and hyphens.
- The rate must be a real number greater than zero (and at most 1,000,000,000).
- Put a room under maintenance, or mark it available again. A room with an active booking cannot be put under maintenance.
- The Status column is colour-coded: green for available, blue for booked, amber for maintenance.
- Delete a room, as long as no active booking depends on it.

### Guest Management
- Register a guest with a name, email address and phone number.
- Names may only contain letters, spaces, apostrophes, hyphens and full stops.
- Email and phone number formats are checked (phone: 7 to 15 digits, with an optional leading `+`).
- Each guest gets an automatic ID (`G001`, `G002`, ...). IDs are never reused, even after a guest is deleted.
- Delete a guest, as long as they have no active booking.

### Booking Management
- Create a booking by choosing a room, a guest, a check-in date and a check-out date.
- The total cost is calculated automatically by the booking itself: number of nights × nightly rate.
- A single booking can cover at most 30 nights.
- Each booking gets an automatic ID (`B001`, `B002`, ...).
- **Check In** a guest on or after their check-in date.
- **Check Out** a guest when they leave. A guest who leaves early is charged only for the nights stayed (at least one).
- **Cancel** a booking that has not been checked in yet.
- **Delete** a booking record once it is cancelled or completed.
- A booking whose whole stay has passed without a check-in (a no-show) is cancelled automatically, so it stops holding its room and guest.

### Sample Data
The program starts with four rooms (101, 102, 201, 301) and two guests already loaded, so it can be demonstrated immediately.

---

## 3. Object State Management

This is the first focus of the brief.

### Room states

A room's state is stored in the `Room` object as a `RoomStatus` enum value.

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE : room added
    AVAILABLE --> BOOKED : guest checks in
    BOOKED --> AVAILABLE : guest checks out
    AVAILABLE --> MAINTENANCE : set maintenance
    MAINTENANCE --> AVAILABLE : mark available
```

| From | To | Allowed? | Why |
|---|---|---|---|
| AVAILABLE | BOOKED | Yes | A guest checks in |
| BOOKED | AVAILABLE | Yes | The guest checks out |
| AVAILABLE | MAINTENANCE | Yes | The room is taken out of service |
| MAINTENANCE | AVAILABLE | Yes | The room is back in service |
| BOOKED | MAINTENANCE | **No** | A guest is staying in the room |
| MAINTENANCE | BOOKED | **No** | Nobody can stay in a room that is out of service |

The two forbidden changes are blocked inside `Room.setStatus()` itself, so no other part of the program can put a room into an impossible state.

A room does not know about bookings, so the rules that depend on them live one level up, in `Hotel.setRoomStatus()`. The screens always go through that method. It refuses to put a room under maintenance while the room has a confirmed or checked-in booking, because the guest would then have nowhere to check in.

The state also changes how the rest of the program behaves:

- A room under `MAINTENANCE` cannot be booked or checked into.
- A `BOOKED` room cannot be deleted, put under maintenance, or manually marked available; the guest must be checked out first.
- A room with an active booking cannot be deleted or put under maintenance; the booking must be cancelled or completed first.

> **Note:** a room is also *shown* as `BOOKED` when a confirmed booking covers today's date, even before the guest has checked in. This is so the receptionist can see that the room is reserved. The room object's own state only becomes `BOOKED` at check-in. One method, `Hotel.getStatusOn(room, date)`, answers "what state is this room in on this date?", and both the Rooms screen and the Dashboard use it, so they always agree.

### Booking states

A booking has its own lifecycle, stored as a `BookingStatus` enum value.

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : booking created
    CONFIRMED --> CHECKED_IN : check in
    CONFIRMED --> CANCELLED : cancel
    CHECKED_IN --> COMPLETED : check out
    CANCELLED --> [*]
    COMPLETED --> [*]
```

The `Booking` class has no public status setter. Its state can only change through three methods, `checkIn()`, `checkOut()` and `cancel()`, and each one checks the current state first. This means the rules below cannot be bypassed by any other part of the program.

- Only a `CONFIRMED` booking can be checked in or cancelled.
- Only a `CHECKED_IN` booking can be checked out.
- `CANCELLED` and `COMPLETED` are final. A finished booking cannot be reopened; a new stay needs a new booking.
- `CANCELLED` and `COMPLETED` bookings no longer hold the room, so the room can be booked again for those dates.

---

## 4. Date Validation with the Java Time API

This is the second focus of the brief. All dates use classes from the `java.time` package.

| Rule | How it is done |
|---|---|
| Dates must be typed as `YYYY-MM-DD` | `LocalDate.parse()`; a `DateTimeParseException` is caught and explained to the user |
| Check-in cannot be in the past | `checkIn.isBefore(LocalDate.now())` |
| Check-out must be after check-in | `checkOut.isAfter(checkIn)` |
| A stay can be at most 30 nights | `ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_STAY_NIGHTS` |
| A room cannot be double-booked | Two stays overlap when `start1.isBefore(end2) && start2.isBefore(end1)` |
| Number of nights | `ChronoUnit.DAYS.between(checkIn, checkOut)` |
| Check-in only during the stay | Today must be on or after the check-in date and before the check-out date |
| Early check-out | The actual check-out date is recorded and the nights stayed are charged |
| No-shows | A confirmed booking is cancelled once today is on or after its check-out date |

**Back-to-back bookings are allowed.** If one guest checks out on 10 December, another guest can check in on 10 December, because the check-out day is not counted as a night.

The validation rules live in `DateValidator` (in the `util` package) and are used by `BookingManager`. `DateValidator.validateBookingDates()` throws an exception with a separate message for each broken rule, so the user is told exactly what to fix. It also accepts "today" as a parameter, so the rules can be tested for any date.

---

## 5. Object-Oriented Programming Concepts Used

| Concept | Where it appears |
|---|---|
| **Classes and objects** | `Room`, `Guest` and `Booking` model real things in the hotel |
| **Encapsulation** | Fields are `private` and reached through methods; `Room.setStatus()` protects the room's state from invalid changes; `Booking` has no status setter at all, only `checkIn()`, `checkOut()` and `cancel()`; fields that never change are `final`; `Hotel` hands out read-only lists, so records can only be added or removed through its own methods |
| **Enums** | `RoomStatus`, `BookingStatus` and `RoomType` limit a value to a fixed list of valid options |
| **Composition** | A `Booking` *has a* `Room` and *has a* `Guest`; a `Hotel` *has* lists of rooms, guests and bookings |
| **Abstraction / separation of concerns** | Data (`model`), rules (`service`, `util`) and screens (`gui`) are kept in separate packages |
| **Inheritance** | Each screen extends Swing's `JPanel`; the main window extends `JFrame` |
| **Constructors with validation** | `Room`, `Guest` and `Booking` refuse to be created with invalid data, so the rules hold no matter which screen or test creates them |
| **Exception handling** | Rules throw `IllegalArgumentException` with a clear message; the screens catch it and show it in a dialog |

---

## 6. Project Structure

```
Hotel-Room-Booking-and-Guest-Management-System/
└── src/
    └── hotelmanagement/
        ├── Main.java                 Starts the application
        ├── SelfCheck.java            Automatic test of the rules (no window)
        │
        ├── model/                    The data
        │   ├── Room.java             A room and its state
        │   ├── RoomStatus.java       AVAILABLE, BOOKED, MAINTENANCE
        │   ├── RoomType.java         SINGLE, DOUBLE, DELUXE, SUITE
        │   ├── Guest.java            A registered guest
        │   ├── Booking.java          A stay: room + guest + dates + cost + state
        │   └── BookingStatus.java    CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED
        │
        ├── service/                  The rules
        │   ├── Hotel.java            Holds all rooms, guests and bookings; room status rules
        │   └── BookingManager.java   Create, cancel, check in, check out
        │
        ├── util/
        │   └── DateValidator.java    Date rules and overlap check
        │
        └── gui/                      The screens
            ├── MainFrame.java        Main window and sidebar navigation
            ├── Theme.java            Shared colours, fonts and component styling
            ├── DashboardPanel.java   Statistics overview
            ├── RoomPanel.java        Room management screen
            ├── GuestPanel.java       Guest management screen
            └── BookingPanel.java     Booking management screen
```

### How the parts work together

1. `MainFrame` creates **one** `Hotel` object and gives it to every screen, so all screens see the same data.
2. When the user clicks a button, the screen reads the form and calls a method on `Hotel` or `BookingManager`.
3. That method checks the rules. If a rule is broken it throws an exception with a message.
4. The screen either refreshes its table or shows the message in a dialog.

### Look and feel

The interface is deliberately plain: a dark sidebar that highlights the current screen, white cards on a light grey background, one blue accent colour for the main action on each screen, and red text for delete buttons. All colours and fonts are defined once in `Theme`, so every screen stays consistent.

---

## 7. Technologies Used

| | |
|---|---|
| Language | Java (JDK 11 or newer; built and tested with JDK 21) |
| User interface | Java Swing |
| Dates | Java Time API (`java.time`) |
| Data storage | In memory, using `ArrayList` |
| External libraries | None |

---

## 8. How to Run

### Requirement

A Java Development Kit (JDK), version 11 or newer. Check with:

```
java -version
```

If it is not installed, on Windows you can install one with:

```
winget install EclipseAdoptium.Temurin.21.JDK
```

Then close and reopen the terminal.

### Get the code

```
git clone https://github.com/Tobi-Martins/Hotel-Room-Booking-and-Guest-Management-System
cd Hotel-Room-Booking-and-Guest-Management-System
```

### Option A: Command line (Windows PowerShell)

Compile:

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
```

Run:

```powershell
java -cp out hotelmanagement.Main
```

On macOS or Linux, compile with:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

### Option B: IntelliJ IDEA

1. Choose **Open** and select the project folder.
2. Go to **File → Project Structure → Project** and choose an installed JDK as the SDK.
3. Open `src/hotelmanagement/Main.java` and click the green **Run** icon next to `main`.

---

## 9. How to Test

### Automatic check

`SelfCheck` runs the important rules without opening the window: cost calculation, overlapping dates, past dates, the maximum stay, invalid rates, invalid guest details, duplicate rooms, the check-in and check-out lifecycle, forbidden state changes for rooms and bookings, maintenance on a reserved room, early check-out charges, no-show cancellation, and deletion rules.

```
java -cp out hotelmanagement.SelfCheck
```

Expected output:

```
All checks passed.
```

### Manual walkthrough

Now start the application:

```
java -cp out hotelmanagement.Main
```

Then follow the steps below in the window. Use today's date wherever the table says *today*.

| # | Action | Expected result |
|---|---|---|
| 1 | Start the app | Dashboard shows 4 rooms, 4 available, 2 guests, 0 bookings |
| 2 | Rooms: add room `101` again | "This room number already exists." |
| 3 | Rooms: add a room with rate `NaN` or `-5` | Rejected: rate must be greater than zero |
| 4 | Guests: register with email `abc` | "Please enter a valid email address." |
| 5 | Bookings: book room 101 from *today* for 2 nights | Booking `B001` created, cost ₦30,000.00 |
| 6 | Bookings: book room 101 again for overlapping dates | "This room is already booked for the selected dates." |
| 7 | Bookings: use a check-in date in the past | "Check-in date cannot be in the past." |
| 8 | Bookings: type a date as `04/12/2026` | "Invalid date format. Use YYYY-MM-DD." |
| 9 | Select `B001`, click **Check Out** | "Only a checked-in booking can be checked out." |
| 10 | Select `B001`, click **Check In** | Booking becomes `CHECKED_IN`; room 101 is `BOOKED` |
| 11 | Rooms: select 101, click **Set Maintenance** | "Room 101 is occupied. Check the guest out first." |
| 12 | Bookings: try to cancel `B001` | "This booking can no longer be cancelled." |
| 13 | Select `B001`, click **Check Out** | Booking becomes `COMPLETED`, charged for 1 night (₦15,000.00) because the guest left early; room 101 is `AVAILABLE` |
| 14 | Rooms: set room 102 to maintenance, then try to book it | "This room is currently under maintenance." |
| 15 | Book a room, then try to delete that room | Error naming the active booking |
| 16 | With that booking still active, select the room and click **Set Maintenance** | Error naming the active booking |
| 17 | Cancel that booking, then delete the booking and the room | Both are removed |
| 18 | Bookings: book a room for more than 30 nights | "A booking cannot be longer than 30 nights." |

Steps 9 to 13 are the clearest demonstration of state management: one room moves from Available to Booked and back, and every invalid move is refused.

---

## 10. Data Storage

The program keeps all data in memory using `ArrayList` collections inside the `Hotel` class.

- No database needs to be installed or configured.
- **All records are lost when the program is closed.** Each run starts again from the sample data.

---

## 11. Known Limitations

- Data is not saved between runs.
- Rooms and guests can be added and deleted, but not edited.
- Dates are typed as text rather than picked from a calendar.
- A room under maintenance cannot be booked even for a future date.
- A room with any active booking, even one far in the future, cannot be put under maintenance until that booking is cancelled or completed.
- A guest who stays past their check-out date is not charged for the extra nights.
- Money is stored as `double`, which is fine for whole Naira amounts but is not what a real payment system would use.
- The same guest can be registered more than once.
- There is no login, so anyone who opens the program can use every feature.

## 12. Future Improvements

- Save data to a file or a database such as MySQL.
- Edit room and guest details.
- A calendar date picker.
- Maintenance with a start and end date.
- Search and filter in the tables.
- User accounts with roles (receptionist, manager).
- Payments, receipts and reports.

---

## Project Information

| | |
|---|---|
| Project | Hotel Room Booking & Guest Management System |
| Group | 13 |
| Language | Java |
| Application type | Desktop application (Java Swing) |

Developed as an academic group project to demonstrate object-oriented programming in Java.
