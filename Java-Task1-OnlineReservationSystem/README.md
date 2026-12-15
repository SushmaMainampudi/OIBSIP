# Online Reservation System (Java)

A train ticket reservation system with a Swing GUI and an SQLite database (JDBC).

## Features
- Login form (access denied for invalid credentials)
- Reservation form: passenger name, train number, train name (auto-filled), class, date, source, destination
- Booking saves to the database and generates a unique PNR
- Confirmation dialog with booking details
- Cancellation: enter PNR, fetch booking details, confirm with an "Are you sure?" dialog
- Input validation: empty fields, numeric train number, valid date (DD-MM-YYYY)
- PreparedStatement used for all queries (prevents SQL injection)

## Files
- `Main`: starts the app and creates the database
- `Database`: all JDBC and SQL code
- `LoginFrame`: login window
- `ReservationFrame`: booking and cancellation tabs

## How to Run
cd src
javac -cp ".;..\lib\sqlite-jdbc-3.41.2.2.jar" *.java
java -cp ".;..\lib\sqlite-jdbc-3.41.2.2.jar" Main

## Demo Login
Username: admin, Password: admin123
Sample trains: 12711, 12759, 12841

## Screenshots
## Screenshots
![Reservation form](screenshots/form.png)
![Booking form filled](screenshots/booking.png)
![Booking confirmation with PNR](screenshots/confirmation.png)
![Ticket cancelled](screenshots/cancelled.png)

## Tech
Java 21, Swing, JDBC, SQLite