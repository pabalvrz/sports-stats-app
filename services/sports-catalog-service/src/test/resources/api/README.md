# Sports API scenarios

These Karate features exercise the REST API over HTTP against the application
and a PostgreSQL Testcontainer. Each scenario creates the data it needs using
unique names; it does not depend on other scenarios or an empty database. The
service README explains the requirements, commands and report locations.

## Endpoint coverage

| Method | Endpoint | Feature | Cases covered |
| --- | --- | --- | --- |
| `POST` | `/sports` | [`create-sport.feature`](create-sport.feature), [`helpers/create-sport.feature`](helpers/create-sport.feature) | Create (201), duplicate name (409), empty, blank or null name (400). |
| `GET` | `/sports/{id}` | [`get-sport.feature`](get-sport.feature) | Retrieve by ID (200); unknown ID (404). Also used to verify persisted changes in other features. |
| `GET` | `/sports/by-name/{name}` | [`get-sport.feature`](get-sport.feature) | Retrieve a sport by name (200). |
| `GET` | `/sports` | [`list-sports.feature`](list-sports.feature) | List sports and filter using `active=true` and `active=false` (200). |
| `PUT` | `/sports/{id}` | [`update-sport.feature`](update-sport.feature) | Rename and verify persistence (200); duplicate name (409); unknown ID (404). |
| `PATCH` | `/sports/{id}/activate` | [`change-sport-status.feature`](change-sport-status.feature) | Activate and verify persistence (200); unknown ID (404). |
| `PATCH` | `/sports/{id}/deactivate` | [`change-sport-status.feature`](change-sport-status.feature) | Deactivate and verify persistence (200); unknown ID (404). |

## `create-sport.feature`

- **Success:** create a sport, check its generated UUID, name, active status
  and `Location` header, then retrieve the saved sport by ID.
- **Errors:** reject a duplicate name with HTTP 409; reject an empty,
  whitespace-only or null name with HTTP 400 and a field validation error.

## `get-sport.feature`

- **Success:** retrieve a created sport by ID and by name, checking the
  returned fields.
- **Error:** retrieving an unknown ID returns HTTP 404 and the error response.

## `update-sport.feature`

- **Success:** rename a sport and retrieve it again to verify persistence.
- **Errors:** reject a duplicate name with HTTP 409 and confirm the original
  sport is unchanged; updating an unknown ID returns HTTP 404.

## `list-sports.feature`

- **Success:** list sports, find a newly created sport, and filter by active
  and inactive state after deactivating it.
- **Errors:** this feature currently has no error scenarios.

## `change-sport-status.feature`

- **Success:** deactivate and reactivate a sport, retrieve it after each
  change to verify persistence, and find it in the active list.
- **Errors:** activating or deactivating an unknown ID returns HTTP 404.

## Shared test data

`helpers/create-sport.feature` creates a uniquely named sport and verifies the
creation response. Other features call it to prepare their own data. Its
`@ignore` tag prevents it from running as a standalone feature; it is still
executed when called. Add new behavior to the relevant feature, or create a
new feature for a separate operation, and keep scenarios independent.
