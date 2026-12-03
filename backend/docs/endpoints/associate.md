# Associate Endpoints

## Overview

Associates are the people registered in the system. This resource supports creation, lookup by ID, updates, deletion, paginated searches, and operations to view and manage an associate's roles. The API accepts and returns external UUIDs as IDs.

## Routes

| Method | Path | Description | Success |
|---|---|---|---|
| `POST` | `/v1/associates` | Create an associate | `201 Created` |
| `GET` | `/v1/associates/{associateId}` | Retrieve an associate by UUID | `200 OK` |
| `PUT` | `/v1/associates/{associateId}` | Update name, email, and password | `200 OK` |
| `DELETE` | `/v1/associates/{associateId}` | Delete an associate | `204 No Content` |
| `POST` | `/v1/associates/search` | Search with filters and pagination | `200 OK` |

## Associate roles

Role assignment operations and role lookups are handled by `AssociateRolesController`:

| Method | Path | Description | Success |
|---|---|---|---|
| `GET` | `/v1/associates/{associateId}/roles` | List an associate's roles with filters and pagination | `200 OK` |
| `GET` | `/v1/associates/{associateId}/roles/{roleId}` | Retrieve a specific role assigned to an associate | `200 OK` |
| `PUT` | `/v1/associates/{associateId}/roles/{roleId}` | Assign a role | `204 No Content` |
| `DELETE` | `/v1/associates/{associateId}/roles/{roleId}` | Remove a role assignment | `204 No Content` |

The collection route accepts optional `id` (UUID), `description`, and `authority` filters. Description and authority use partial, case-insensitive matching. Pagination uses Spring Data parameters, with a default size of `5` and ascending sort by `description`. The response uses the same page structure shown above, with role items containing `id`, `description`, and `authority`.

The role-specific `GET` returns the role object directly. If either the associate does not exist or the role is not assigned to that associate, the API responds with `404 Not Found`. Removing an associate's last role is not allowed and returns `400 Bad Request`.

## Create an associate

**Request**

```http
POST /v1/associates
Content-Type: application/json
```

```json
{
  "name": "Ana Costa",
  "email": "ana.costa@email.com",
  "password": "Password@123",
  "documentNumber": "067.380.100-44"
}
```

All fields are required. The name is limited to 255 characters; the email must have a valid format; and the document number must be a valid Brazilian CPF. The password must have at least 8 characters, including an uppercase letter, a lowercase letter, a digit, and a special character.

When creating an associate, the service rejects duplicate emails and CPF numbers, hashes the password, and assigns the `ROLE_ASSOCIATE` role created by the roles migration. The password and roles are not included in the response DTO.

**`201 Created` response**

```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "name": "Ana Costa",
  "email": "ana.costa@email.com",
  "documentNumber": "067.380.100-44"
}
```

## Retrieve, update, and delete

`GET /v1/associates/{associateId}` takes the UUID in the path and returns an associate in the format shown above. If the associate does not exist, the API returns `404 Not Found`.

`PUT /v1/associates/{associateId}` accepts `name`, `email`, and `password` (all required and validated as during creation; the CPF cannot be changed through this route). The email can remain unchanged; if it is changed, it must not already belong to another associate. The response is `200 OK` with the updated associate DTO.

```json
{
  "name": "Ana Costa",
  "email": "ana.new@email.com",
  "password": "NewPassword@123"
}
```

`DELETE /v1/associates/{associateId}` returns `204 No Content`. Deletion fails with `400 Bad Request` if the associate is in use (for example, referenced by votes).

## Search associates

**Request**

```http
POST /v1/associates/search?page=0&size=5&sort=name,asc
Content-Type: application/json
```

```json
{
  "associateId": null,
  "name": "ana",
  "email": null,
  "documentNumber": null
}
```

All filters are optional and combined with `AND`. Name and email use partial, case-insensitive matching; UUID and document number use exact matching. With no filters, the route returns all associates in pages.

Pagination parameters follow Spring Data conventions: `page` is zero-based, `size` sets the page size, and `sort` accepts the public fields `id`, `name`, `email`, and `documentNumber` with direction `asc` or `desc`. The default is page `0`, size `5`, sorted by name ascending.

**Abbreviated `200 OK` response**

```json
{
  "content": [
    {
      "id": "123e4567-e89b-12d3-a456-426614174000",
      "name": "Ana Costa",
      "email": "ana.costa@email.com",
      "documentNumber": "067.380.100-44"
    }
  ],
  "size": 5,
  "totalElements": 1,
  "totalPages": 1,
  "number": 0
}
```

## Code flow and errors

The controller maps request data through `AssociateInputMapper`, delegates business rules and persistence to `AssociateService`, and maps results with `AssociateOutputMapper`. Searches use `AssociateSpec` to build predicates and `PageTranslate` to map public sort field names to entity properties. Role assignments are stored in the `TB_ASSOCIATE_ROLE` relationship table.

Validation errors and business rule violations return `400 Bad Request`; missing resources return `404 Not Found`. Error responses use the API's standard DTO. The current configuration permits all requests and does not require authentication (`WebSecurityConfig`).

## Implementation references

- Controller: `src/main/java/br/com/gabrielferreira/votacao/api/controllers/AssociateController.java`
- DTOs: `api/dtos/input/AssociateInputDTO.java`, `UpdateAssociateInputDTO.java`, `AssociateFilterDTO.java`, `api/dtos/output/AssociateOutputDTO.java`, and `RoleOutputDTO.java`
- Services: `domain/services/AssociateService.java`; role queries are in `domain/services/RoleService.java`
- Search and pagination: `domain/specs/AssociateSpec.java`, `domain/specs/RoleSpec.java`, and `core/utils/PageTranslate.java`
- Entity and repository: `domain/entities/AssociateEntity.java` and `domain/repositories/AssociateRepository.java`
- Password validation: `api/validation/StrongPasswordValidator.java`
- Error handler: `api/exceptions/handler/ApiExceptionHandler.java`
