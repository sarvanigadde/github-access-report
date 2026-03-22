# GitHub Access Report Service

## Overview

This project is a Spring Boot application that integrates with the GitHub API to generate 
a report showing which users have access to which repositories within a given organization.

The application authenticates securely using a GitHub Personal Access Token (PAT), retrieves
repository and user data, and exposes a REST API endpoint that returns a structured access report.

---

## Features

* Retrieve all repositories of a GitHub organization
* Fetch users associated with each repository
* Map users to repositories they can access
* Identify access levels (ADMIN / WRITE / READ) where possible
* Provide total repository count
* Parallel processing for better performance
* Fallback mechanism to handle API restrictions
* Global exception handling

---

## Project Structure

```
com.sarvani.github_access_report
│
├── controller/        # REST API layer
├── service/           # Business logic
├── client/            # GitHub API integration
├── dto/               # API response objects
├── model/github/      # GitHub API response models
├── exception/         # Error handling
```

---

## Design Approach

* Follows **Controller → Service → Client architecture**
* Uses DTOs for clean API responses
* Uses separate models for GitHub API mapping
* No database is used (stateless design)
* Uses **parallelStream()** for performance optimization

---

## Authentication

This application uses a **GitHub Personal Access Token (PAT)**.

### Steps to Generate Token:

1. Go to GitHub → Settings → Developer Settings → Personal Access Tokens
2. Generate a token with:

    * `repo`
    * `read:org`

### Configuration

Add the token in `application.properties`:

```
github.token=YOUR_GITHUB_TOKEN
```

> The token is securely used in API requests and not exposed.

---

## API Endpoint

### Get Access Report

```
GET /api/access-report?org={organization}
```

### Example

```
http://localhost:8080/api/access-report?org=google
```

---

## Sample Response

```json
{
  "userToRepos": {
    "alice": [
      { "repoName": "repo1", "accessType": "ADMIN" }
    ],
    "bob": [
      { "repoName": "repo2", "accessType": "READ" }
    ]
  },
  "totalRepositories": 2
}
```

---

## Scalability Considerations

* Supports:

    * 100+ repositories
    * 1000+ users
* Uses parallel processing to reduce execution time
* Avoids unnecessary sequential API calls
* Implements pagination for GitHub API

---

## Error Handling

* Custom exception: `GitHubApiException`
* Global exception handler
* Handles:

    * API failures
    * Permission issues (403)
    * Unexpected runtime errors

---

## Access Level Handling

The application determines user access levels using GitHub APIs:

* Uses **Collaborators API** to fetch permissions:

    * ADMIN → admin access
    * WRITE → push access
    * READ → pull access

* If permission data is unavailable:

    * Defaults access level to **READ**

* If collaborators API fails (due to restrictions):

    * Falls back to **Contributors API**

> GitHub restricts permission data unless the token has sufficient privileges (admin/push access).
> This fallback ensures the report remains complete.

---

## Assumptions

* The provided GitHub token has access to the organization
* API rate limits are within acceptable range
* Contributors represent users with repository activity

---

## Design Decisions

* Used fallback strategy to handle GitHub API permission restrictions
* Maintained stateless architecture (no database)
* Ensured performance using parallel processing
* Prioritized completeness of report over strict permission accuracy

---

## How to Run

1. Clone the repository:

```
git clone <your-repo-url>
```

2. Navigate to project:

```
cd github-access-report
```

3. Add GitHub token:

```
github.token=YOUR_GITHUB_TOKEN
```

4. Run the application:

```
mvn spring-boot:run
```

5. Call API:

```
http://localhost:8080/api/access-report?org=your-org
```

---

## Future Enhancements

* Rate limit handling
* Caching (Redis)
* Async processing with WebClient
* Swagger API documentation

---

## Conclusion

This project demonstrates a scalable, clean, and maintainable backend solution to generate
GitHub repository access reports using Spring Boot, while handling real-world API constraints effectively.
