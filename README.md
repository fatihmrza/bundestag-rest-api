# Bundestag REST API

Java application provides information about Bundestag speakers and speeches in JSON format.

Java application uses Javalin. Provided `ParliamentService` to read data from MongoDB.
## Requirements

- Java 21
- Maven
- Internet access for the database connection

## Start

Open the project as a Maven project and load the dependencies. Run `Main` to start the server on port `7070`.

Swagger UI: [http://localhost:7070/swagger](http://localhost:7070/swagger)

OpenAPI definition: [http://localhost:7070/openapi](http://localhost:7070/openapi)

## Routes

| Route | Description |
|---|---|
| `/speakers` | Lists speakers |
| `/speakers/{id}` | Returns one speaker |
| `/speeches` | Lists speeches |
| `/speeches/{id}` | Returns one speech |

Speakers can be filtered by `party` and `period`. Speeches can be filtered by `speakerId`, `period`, `from` and `to`. Filters can be combined. Dates in requests use `yyyy-MM-dd`.

Examples:

```text
/speakers?party=SPD&period=20
/speeches?speakerId=11005212&period=21
/speeches?from=2025-05-01&to=2025-05-31
```

## Structure

- `factory`: Converts database documents into Java objects.
- `objects`: Contains `SpeakerMongo` and `SpeechMongo`.
- `handler`: Defines the REST routes and OpenAPI documentation.
- `uml`: Contains the class diagram and LaTeX source.

## Tests

`FactoryTest` checks how documents get converted and how speakers are referenced. `RESTHandlerTest` covers routes, filters and error responses.

Run the tests from `src/test/java` in IntelliJ. Start `Main` before you run the REST tests. You will need database access for the integration tests.