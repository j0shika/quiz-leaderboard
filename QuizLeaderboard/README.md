# Quiz Leaderboard System

A Java application that polls a quiz API, deduplicates score events, builds a leaderboard, and submits the result.

## Prerequisites

- Java 17+
- Maven 3.8+

## Project Structure

```
QuizLeaderboard/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── QuizLeaderboard.java
```

## How It Works

1. Calls `GET /quiz/messages` 10 times (poll 0–9) with a 5-second delay between each call.
2. For each event, generates a unique key using `roundId + participant`.
3. Skips any event whose key has already been seen (deduplication).
4. Aggregates unique scores per participant.
5. Sorts participants by total score in descending order.
6. Submits the leaderboard once via `POST /quiz/submit`.

## Setup & Run

```bash
git clone https://github.com/your-username/quiz-leaderboard.git
cd quiz-leaderboard
mvn clean package
java -jar target/quiz-leaderboard-1.0.jar
```

## API Endpoints Used

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/quiz/messages?regNo=&poll=` | Fetch quiz events for a given poll index |
| POST | `/quiz/submit` | Submit final leaderboard |

## Registration Number

`RA2311030020024`
