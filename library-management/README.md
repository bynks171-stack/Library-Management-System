# Library Management System

## Description

- A CLI program of a library management system
- Users can manage books, members, loans and overdue fines

## Languages and Technologies used

- Java

## Project requirements

- A Java 17 or newer JDK

## Project folder structure

```text
library-management/
├── src/
│   ├── Book.java
│   ├── DailyFinePolicy.java
│   ├── FinePolicy.java
│   ├── Identifiable.java
│   ├── Json.java
│   ├── JsonRepository.java
│   ├── LibraryService.java
│   ├── Loan.java
│   ├── Main.java
│   ├── Member.java
│   ├── MemberFactory.java
│   ├── Person.java
│   ├── Repositories.java
│   └── Repository.java
└── README.md
```

## Installation & setup guide

1. Open a terminal in this folder
2. Compile the project:

   ```powershell
   javac -encoding UTF-8 -d out src/*.java
   ```

3. Run the program:

   ```powershell
   java -cp out Main
   ```
   
## Notes:

- The program will create JSON data files in a `data` folder when the records are saved