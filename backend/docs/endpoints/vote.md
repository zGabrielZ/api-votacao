# Vote Endpoint

## Overview

A vote records an associate's choice in a voting session. The route is nested under the session: the session UUID is provided in the path, while the request body contains the associate UUID and the selected option. This endpoint only records votes; there are no routes to retrieve, update, or delete a vote.

## Route

| Method | Path | Success |
|---|---|---|
| `POST` | `/v1/voting-sessions/{votingSessionId}/votes` | `201 Created` |

## Cast a vote

**Request**

```http
POST /v1/voting-sessions/3fa85f64-5717-4562-b3fc-2c963f66afa6/votes
Content-Type: application/json
```

```json
{
  "associateId": "123e4567-e89b-12d3-a456-426614174000",
  "voteOption": "YES"
}
```

- `votingSessionId`: session UUID in the path.
- `associateId`: required and must identify an existing associate.
- `voteOption`: required; accepted values are `YES` and `NO`.

**`201 Created` response**

No response body.

## Business rules

- The session must exist and have `OPEN` status.
- The current time is evaluated in UTC and must be within the voting interval: the start is inclusive and the end is exclusive (`start <= now < end`).
- The associate must exist.
- An associate can vote only once per agenda, even if that agenda has multiple sessions. A database unique constraint on (`ID_AGENDA`, `ID_ASSOCIATE`) enforces this rule.
- The vote's agenda is obtained from its session and is not accepted in the request body. This prevents a client from specifying an agenda different from the one associated with the session.

If the session is closed or outside its allowed time window, or the associate has already voted on that agenda, the API returns `400 Bad Request`. Missing session or associate IDs result in `404 Not Found`. The exception handler also maps violations of the specific unique constraint to a `400` response indicating that a vote has already been cast.

## Code flow

1. `VoteController` receives the session UUID and validates the DTO.
2. `VoteInputMapper` creates an entity with initial references to the session and associate.
3. `VoteService.create` reloads the session and associate through their internal services, gets the agenda from the session, and validates the status and time window.
4. The repository persists the vote. The transaction and database unique constraint protect the write, including concurrent attempts.

## Implementation references

- Controller: `src/main/java/br/com/gabrielferreira/votacao/api/controllers/VoteController.java`
- Input and mapping: `api/dtos/input/VoteInputDTO.java` and `api/mappers/vote/input/VoteInputMapper.java`
- Service and business rules: `domain/services/VoteService.java`
- Entity and repository: `domain/entities/VoteEntity.java` and `domain/repositories/VoteRepository.java`
- Option enum: `domain/enums/VoteOption.java`
- Unique constraint: `src/main/resources/db/migration/V0.5__enforce_one_vote_per_agenda.sql`
- Error handling: `api/exceptions/handler/ApiExceptionHandler.java`

## Access note

The current application configuration permits all requests and does not require authentication (`WebSecurityConfig`). Therefore, although the route accepts an associate UUID in the request body, the current code does not automatically associate a vote with the authenticated identity of the caller.
