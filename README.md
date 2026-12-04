# 1-Support Desk

- A web application that helps with the management of technical problems tickets :
-> a client reports a problem, a technician handles it, and a monthly report summarizes the activity.

# 2-Features

- Create a ticket (client, application, title, description, priority P1 to P4)
- List tickets, filter by status, priority and client, and spot overdue tickets
- Open a ticket and add comments
- Move a ticket through the status workflow
- Create and list clients (API only; the UI uses a drop-down list)
- Monthly report per client

# 3-technologies
- Java 21
- Spring Boot
- Maven
- React
- Node.js
- PostgreSQL
- Flyway
- Python

# 4-Getting started
Prerequisites : Java 21, Maven, PostgreSQL 16+ (with psql), Node.js LTS, Python 3, Git

1. Create the database
- psql -U postgres -c "CREATE DATABASE supportdesk;"

2. Set the environment variables 
# Linux / macOS
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/supportdesk
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
# Windows PowerShell
[$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/supportdesk"]
[$env:SPRING_DATASOURCE_USERNAME="postgres"]
[$env:SPRING_DATASOURCE_PASSWORD="your_password"]

3. Start the backend :
- cd backend
- mvn spring-boot:run
->Flyway creates the tables, indexes and view on startup. Check the API at http://localhost:8080/api/health

4. Start the frontend :

cd frontend
npm install
npm run dev

Open http://localhost:5173


# 5-Sprints
- Sprint 1 : squelette, base de données (Flyway), API clients, données de test, squelette React
- Sprint 2 : tickets, workflow des statuts, commentaires, tests
- Sprint 3 : écrans React, rapport mensuel, documentation

# 6-Business logic rules 
- Properties :
|Priority         |due date| 
| P1 Bloquant     | 8       |
| P2 Majeur       | 48      |
| P3 Mineur       | 120     |
| P4 Évolution    | aucune  |

- Status
From	       |Allowed next status
------------------------------------
NEW	           |IN_PROGRESS
IN_PROGRESS	   |WAITING_CLIENT, RESOLVED
WAITING_CLIENT |IN_PROGRESS
RESOLVED	   |CLOSED, IN_PROGRESS (reopening)
CLOSED	       |None

Any other transition is rejected with HTTP 409.

- Validation
  Title: 5 to 120 characters.
  Description and priority are required.
  Impact is required for P1 and P2.
  The client must exist.
  Comments: author required, text from 1 to 2,000 characters.
  Priority and title cannot change after creation.
  Tickets cannot be deleted (they are closed). Comments cannot be edited.
  All errors share the same JSON format: code, message and per-field details.
  A ticket is overdue if its due date has passed and it is neither RESOLVED nor CLOSED

## 7-Tests Unitaire

mvn test "-Dtest=PriorityTest,StatusTest,TicketStatusTest,CommentTest,TicketServiceTest,MonthlyReportCalculatorTest"