# Role Endpoints

## Overview

A role represents a permission or responsibility that can be assigned to an associate. Currently, the API only exposes read operations for roles; there are no endpoints to create, update, or delete them.

Default roles are inserted by the `V0.7__insert_default_roles.sql` migration:

| Description | Authority |
|---|---|
| Administrator | `ROLE_ADMIN` |
| Associate | `ROLE_ASSOCIATE` |
| Moderator | `ROLE_MODERATOR` |

## Routes

| Method | Path | Description | Success |
|---|---|---|---|
| `GET` | `/v1/roles` | List all roles | `200 OK` |
| `GET` | `/v1/roles/{roleId}` | Retrieve a role by UUID | `200 OK` |

## List roles

**Request**

```http
GET /v1/roles
```

The response is an array sorted by `authority` in ascending order:

```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "description": "Associate",
    "authority": "ROLE_ASSOCIATE"
  }
]
```

## Retrieve a role by UUID

**Request**

```http
GET /v1/roles/123e4567-e89b-12d3-a456-426614174000
```

**`200 OK` response**

```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "description": "Associate",
  "authority": "ROLE_ASSOCIATE"
}
```

`roleId` is the external UUID, not the internal numeric ID. If the UUID is valid but does not match an existing role, the API returns `404 Not Found`.

## Code flow

`RoleController` delegates queries to `RoleService`. The list operation retrieves roles from the repository already sorted by authority; the individual lookup uses `findByIdExternalUuid`. `RoleOutputMapper` converts entities to `RoleOutputDTO`, which exposes only the UUID, description, and authority.

Associates can also view and assign roles through the routes documented in [associate.md](associate.md). The relationship is Many-to-Many; a newly created associate is automatically assigned the `ROLE_ASSOCIATE` role.

## Errors and current configuration

A missing role returns `404 Not Found`; errors use the API's standard response format. These routes are currently public: `WebSecurityConfig` configures `permitAll()` for application requests.

## Implementation references

- Controller: `src/main/java/br/com/gabrielferreira/votacao/api/controllers/RoleController.java`
- DTO and mapper: `api/dtos/output/RoleOutputDTO.java` and `api/mappers/role/output/RoleOutputMapper.java`
- Service: `domain/services/RoleService.java`
- Entity and repository: `domain/entities/RoleEntity.java` and `domain/repositories/RoleRepository.java`
- Migrations: `src/main/resources/db/migration/V0.6__create_table_role_and_associate_role.sql` and `V0.7__insert_default_roles.sql`
