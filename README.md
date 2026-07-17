# github-automation

Small Spring Boot API to create GitHub repositories (public/private), clone them locally, add an initial README, commit, and push.

## Requirements

- Java 17+
- Maven 3.9+
- GitHub Personal Access Token (PAT) with repository permissions

## Configuration

Set values in src/main/resources/application.yml:

- github.username: your GitHub username
- github.token: loaded from GITHUB_TOKEN environment variable

Set the token:

Windows CMD:

set GITHUB_TOKEN=ghp_xxxxxxxxxxxxxxxxx

PowerShell:

$env:GITHUB_TOKEN="ghp_xxxxxxxxxxxxxxxxx"

Linux/macOS:

export GITHUB_TOKEN=ghp_xxxxxxxxxxxxxxxxx

## Run

mvn spring-boot:run

## API

POST /api/github/create/frontend

Request body:

{
  "repositoryName": "igihe-cy-ubuntu-frontend",
  "deployAppName": "igihecyubuntu_frontend",
  "frontendPort": 5173,
  "private": true
}

Response:

{
  "repositoryUrl": "github_repository_url_here",
  "accessUrl": "frontend_subdomain_access_url_here"
}

POST /api/github/create/backend

Request body:

{
  "repositoryName": "igihe-cy-ubuntu-backend",
  "backendDeployAppName": "igihecyubuntu_backend",
  "backendPort": 8192,
  "private": true
}

Response:

{
  "repositoryUrl": "github_repository_url_here",
  "accessUrl": "backend_subdomain_access_url_here"
}

POST /api/github/create

Request body:

{
  "repositoryName": "spring-demo",
  "private": true
}

GET /api/github/ports

Response:

[
  {
    "appType": "frontend",
    "appName": "igihecyubuntu_frontend",
    "port": 5173,
    "createdAt": "2026-07-17T09:23:51.123Z"
  },
  {
    "appType": "backend",
    "appName": "igihecyubuntu_backend",
    "port": 8192,
    "createdAt": "2026-07-17T09:24:20.123Z"
  }
]

## What it does

1. Creates the target GitHub repository.
2. Clones it locally into ./{repositoryName}.
3. Adds README.md.
4. For frontend endpoint, adds .github/workflows/frontend-cicd.yml with deploy path/script values populated from deployAppName and frontendPort.
5. For backend endpoint, adds .github/workflows/backend-cicd.yml with deploy path/script values populated from backendDeployAppName and backendPort.
6. Creates an initial commit.
7. Pushes back to GitHub.

## Next enhancement

Replace README generation in GitService with template copy logic so one API call can publish a full starter project (Spring Boot/React/Nginx/Docker).
