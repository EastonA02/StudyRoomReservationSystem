Study Room Reservation System

COMP 371
Easton Abel

**Description**

A console application that allows students to create, modify, cancel and check into study room reservations. Library staff can also mark rooms as unavailable. Room and reservation information is stored in MongoDB.

**Technologies**

- Java 21.0.8 LTS
- Maven
- MongoDB Atlas
- MongoDB Java Driver 5.2.1

**Setup**

1. Clone the repository and open it in IntelliJ.
2. Set the project SDK to Java 21.
3. Reload Maven to install the dependencies.
4. Create a mongodb.properties file in the project root.
5. Add the following two lines using your own MongoDB connection string:

mongodb.uri=YOUR_CONNECTION_STRING

mongodb.database=study_room_reservation

**Running the application**

Run Main.java in the presentation package.

Three study rooms (R101, R102 and R103) are automatically created if the rooms collection is empty.

Students can enter a student ID and make reservations for the current day using hourly time slots.

**Design patterns**

- Repository: separates database access from application logic.
- State: controls what actions can be performed based on reservation status.
- Chain of Responsibility: checks room availability, valid times and overlapping reservations.

**Testing**

All five main features and database persistence were tested manually. Due to time constraints, automated tests were not implemented.

**GitHub**

https://github.com/EastonA02/StudyRoomReservationSystem

**Video demonstration**
https://www.youtube.com/watch?v=FSImjd2ARro
