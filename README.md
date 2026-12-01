Hotel Room Booking & Guest Management System

A Java-based desktop application developed to simplify hotel operations through room management, guest registration, and booking management. The system provides a graphical user interface built with Java Swing and demonstrates object-oriented programming principles.

Features

- Dashboard: Displays an overview of hotel operations, including total rooms, available rooms, registered guests, bookings, and booking values.
- Room Management: Add and manage hotel rooms, specify room types and nightly rates, and update room availability or maintenance status.
- Guest Management: Register guests and store their basic information, including names, email addresses, and phone numbers.
- Booking Management: Create, view, and cancel reservations.
- Date Validation: Validates check-in and check-out dates and prevents invalid booking periods.
- Room Availability: Prevents overlapping reservations for the same room.
- Maintenance Management: Allows rooms to be marked as under maintenance and restored to available status.

Technologies Used

- Programming Language: Java
- GUI Framework: Java Swing
- Date and Time API: Java Time API ("java.time")
- Development Environment: IntelliJ IDEA
- Data Storage: In-memory storage using Java collections

Prerequisites

Before running the application, ensure you have:

- Java Development Kit (JDK) installed.
- IntelliJ IDEA or another Java-compatible IDE.

The project was developed using JDK 27.

Installation and Setup

1. Clone the Repository

Open your terminal and run:

git clone https://github.com/Tobi-Martins/Hotel-Room-Booking-and-Guest-Management-System


2. Open the Project

1. Launch IntelliJ IDEA.
2. Select Open.
3. Navigate to the cloned project folder.
4. Allow IntelliJ IDEA to load and configure the project.

3. Configure the JDK

Ensure that the project SDK is set to an installed JDK compatible with the project.

In IntelliJ IDEA:

1. Open File → Project Structure.
2. Select Project.
3. Choose your installed JDK as the Project SDK.
4. Apply the changes.

How to Run the Application

1. Navigate to the "src/hotelmanagement/gui" package.
2. Open "MainFrame.java".
3. Locate the "main()" method.
4. Click the green Run icon beside the method, or right-click the file and select Run 'MainFrame.main()'.

The Hotel Management System graphical interface should launch.

Project Structure

HotelManagementSystem/
│
└── src/
    └── hotelmanagement/
        │
        ├── model/
        │   ├── Room.java
        │   ├── RoomStatus.java
        │   ├── Guest.java
        │   ├── Booking.java
        │   └── BookingStatus.java
        │
        ├── service/
        │   ├── Hotel.java
        │   └── BookingManager.java
        │
        ├── util/
        │   └── DateValidator.java
        │
        └── gui/
            ├── MainFrame.java
            ├── DashboardPanel.java
            ├── RoomPanel.java
            ├── GuestPanel.java
            └── BookingPanel.java

Package Description

Package| Responsibility
"model"| Contains the core entities and status definitions used by the application.
"service"| Handles hotel data management and booking operations.
"util"| Contains reusable utility classes for date validation.
"gui"| Contains the graphical user interface and application screens.

Database and Data Storage

This project currently uses in-memory storage rather than a relational database.

Java collections ("ArrayList") are used to store room, guest, and booking records while the application is running.

Important: No database installation, configuration, or connection is required.

Since the application uses in-memory storage, all records are temporary and will be lost when the application is closed.

Object-Oriented Programming Concepts

The project demonstrates key Object-Oriented Programming concepts, including:

- Encapsulation: Data and related methods are organised within classes.
- Abstraction: The application separates its data models, business logic, and graphical interface.
- Enums: Room and booking statuses are represented using enumerated types.
- Object Composition: Bookings associate guest and room objects.
- Modularity: The application is divided into packages with distinct responsibilities.

Future Improvements

Potential improvements include:

- Integration with a relational database such as MySQL.
- User authentication and role-based access.
- Payment processing.
- Booking history and reporting.
- Persistent data storage.
- Improved room availability management.

Project Information

Project: Hotel Room Booking & Guest Management System
Group: 13
Language: Java
Application Type: Desktop Application

---

Developed as an academic group project to demonstrate Java programming and Object-Oriented Programming concepts.
