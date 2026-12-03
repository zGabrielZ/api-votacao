# Voting Session Endpoints

## Overview

A voting session defines the period during which votes can be cast on an agenda. It is created for an existing agenda, starts with `OPEN` status, and changes to `CLOSED` when it expires. Results are available only after the session is closed.

## Routes

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/v1/agenda/{agendaId}/voting-sessions` | Create a session for an agenda | `201 Created` |
| `GET` | `/v1/voting-sessions/{votingSessionId}/results` | Retrieve results for a closed session | `200 OK` |

## Create a session

**Request**

```http
POST /v1/agenda/55c318b4-685d-4920-b769-a9eecb876bba/voting-sessions
Content-Type: application/json
```

```json
{
  "votingStartTime": "2026-12-03T10:00:00Z",
  "votingEndTime": "2026-12-03T11:00:00Z"
}
```

Both timestamps are required, use ISO-8601 with an offset, and must be equal to or later than the time they are validated. The end time must also be strictly later than the start time. The agenda UUID is provided in the path and must identify an existing agenda.

**`201 Created` response**

```json
{
  "id": "80354266-cbab-4a83-a233-6e0d3c158e6d",
  "votingStartTime": "2026-12-03T10:00:00Z",
  "votingEndTime": "2026-12-03T11:00:00Z",
  "votingStatus": "OPEN"
}
```

The entity sets the status to `OPEN` when a new session is persisted; clients cannot choose this field. The response omits the associated agenda and audit fields.

## Retrieve results

**Request**

```http
GET /v1/voting-sessions/80354266-cbab-4a83-a233-6e0d3c158e6d/results
```

**`200 OK` response**

```json
{
  "yesVotes": 10,
  "noVotes": 5,
  "totalVotes": 15
}
```

The request returns `404 Not Found` if the session does not exist and `400 Bad Request` if it is not yet `CLOSED`. The repository calculates these totals from the `YES` and `NO` votes associated with that session.

## Session closing

`VotingSessionScheduler` automatically closes sessions when the `voting-session.scheduler.enabled` property is enabled. On each run, `VotingSessionService.closeExpiredVotingSessions` updates `OPEN` sessions whose end time has passed to `CLOSED`, using the current UTC time. The run interval is configured by `voting-session.scheduler.interval`.

The status is stored as an enum (`OPEN`/`CLOSED`). The results endpoint does not close a session on demand; the session must already have been closed.

## Code flow

1. `VotingSessionController.create` receives the agenda UUID and validates `VotingSessionInputDTO`.
2. `VotingSessionInputMapper` builds the entity and associates the agenda UUID with it.
3. `VotingSessionService.create` validates the timestamp order, retrieves the agenda, associates the persisted agenda entity, and saves the session.
4. `VotingSessionOutputMapper` converts the persisted entity to the response DTO.
5. To retrieve results, the service loads the session, validates its status, and queries the repository's aggregated projection.

## Errors and current configuration

Invalid data and business rule violations return `400 Bad Request`; missing sessions or agendas return `404 Not Found`. Error responses use the API's standard format (`status`, `title`, `detail`, `message`, `timestamp`, and, when applicable, `fields`).

The current security configuration permits all requests and does not require authentication (`WebSecurityConfig`).

## Implementation references

- Controller: `src/main/java/br/com/gabrielferreira/votacao/api/controllers/VotingSessionController.java`
- DTOs: `api/dtos/input/VotingSessionInputDTO.java`, `api/dtos/output/VotingSessionOutputDTO.java`, and `VotingSessionResultOutputDTO.java`
- Mappers: `api/mappers/votingsession/input/VotingSessionInputMapper.java` and `api/mappers/votingsession/output/VotingSessionOutputMapper.java`
- Service: `domain/services/VotingSessionService.java`
- Entity and repository: `domain/entities/VotingSessionEntity.java` and `domain/repositories/VotingSessionRepository.java`
- Scheduler and status: `domain/scheduler/VotingSessionScheduler.java` and `domain/enums/VotingSessionStatus.java`
