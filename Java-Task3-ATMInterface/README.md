## Screenshots
![Login](screenshots/login.png)
![Transaction](screenshots/transaction.png)
![History](screenshots/history.png)
![Exit](screenshots/exit.png)
# ATM Interface (Java)

A Java ATM simulation with a Swing GUI, built with object-oriented design.

## Features
- Login with User ID and PIN (blocked after 3 wrong attempts)
- Transaction History (current session)
- Withdraw, with an "Insufficient Funds" check
- Deposit
- Transfer to another account
- Quit

## Classes
- `Main`: starts the application
- `ATMGui`: window and menu
- `ATM`: console version of the menu
- `Bank`: stores accounts and handles authentication
- `Account`: balance, PIN, and transaction list
- `Transaction`: one record (type, amount, time, details)

## How to Run
cd src
javac *.java
java Main

## Demo Login
User ID 1001, PIN 1234 (second account: 1002 / 5678)

## Screenshots
![Login](screenshots/login.png)
![Transaction](screenshots/transaction.png)
![History](screenshots/history.png)
![Exit](screenshots/exit.png)

## Tech
Java 21, Swing, ArrayList, OOP (encapsulation)