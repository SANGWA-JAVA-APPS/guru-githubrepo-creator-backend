# Backend Repository Creation API

This document explains the JSON object to POST when creating a backend repository.

## Endpoint

- Method: `POST`
- URL: `/api/github/create/backend`
- Content-Type: `application/json`

## Request JSON Structure

```json
{
  "repositoryName": "igihe-cy-ubuntu-backend",
  "backendDeployAppName": "igihecyubuntu_backend",
  "backendPort": 8192,
  "private": true
}
```

## Request Parameters

| Field | Type | Required | Description | Example |
| --- | --- | --- | --- | --- |
| `repositoryName` | string | Yes | Name of the GitHub repository to create. | `igihe-cy-ubuntu-backend` |
| `backendDeployAppName` | string | Yes | App folder name used in deployment script and backup path. | `igihecyubuntu_backend` |
| `backendPort` | number | Yes | Backend runtime port used in deploy script. Must be between 1 and 65535. | `8192` |
| `private` | boolean | Yes | Whether the GitHub repo should be private. | `true` |

## Validation Rules

- `repositoryName` must not be blank.
- `backendDeployAppName` must contain only letters, numbers, `_`, or `-`, and be 3-80 characters.
- `backendPort` must be in the range 1-65535.

## Success Response

```json
{
  "repositoryUrl": "https://github.com/<user>/igihe-cy-ubuntu-backend.git",
  "accessUrl": "https://igihecyubuntu-backend.codeguru-pro.com"
}
```

## cURL Example

```bash
curl -X POST "http://localhost:8080/api/github/create/backend" \
  -H "Content-Type: application/json" \
  -d '{
    "repositoryName": "igihe-cy-ubuntu-backend",
    "backendDeployAppName": "igihecyubuntu_backend",
    "backendPort": 8192,
    "private": true
  }'
```

## Public URL

When the app is running, open:

- `/backend-api.md`

Example locally:

- `http://localhost:8080/backend-api.md`
