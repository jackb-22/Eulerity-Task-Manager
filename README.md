# AI-Powered Task Manager

A Java 17 and Spring Boot REST API for managing daily tasks, featuring a vanilla HTML/JS frontend and an AI-powered endpoint that parses natural language into structured task data. 

Built for the Eulerity Backend Engineering Intern Take-Home Assessment.

## Features
- **Full CRUD API**: Create, Read, Update, and Delete tasks.
- **AI Suggestion Engine**: Converts raw text (e.g., *"Remind me to buy milk tomorrow high priority"*) into a structured JSON `Task` object using an OpenAI-compatible API.
- **Simple UI**: A clean, single-page vanilla JavaScript frontend served automatically by Spring Boot to interact with all API endpoints.
- **Robust Error Handling**: Standardized JSON error responses for 404 Not Found and 400 Bad Request (validation) errors.

## Prerequisites
- **Java 17** (or higher) must be installed.
- No external database or build tool installation is required (uses in-memory H2 database and the included Gradle wrapper).



## How to Run
1. **Java 17**: Ensure you have Java 17 or higher installed (`java -version`).
2. **Clone the Repo**: 
   ```bash
   git clone https://github.com/jackb-22/Eulerity-Task-Manager.git
   cd Eulerity
   
You can build and start this project with a single command from the root directory:

```bash
./gradlew bootRun
```

Once the application starts:
- **Frontend UI**: Open your browser and navigate to `http://localhost:8080`
- **REST API base URL**: `http://localhost:8080/api/tasks`

### Testing the AI Endpoint
By default, the `application.properties` file uses a mock API key (`sk-your-mock-api-key-here`). 
- **To run the unit/integration tests (`./gradlew test`)**: No real key is needed. The external API call is fully mocked using Spring's `MockRestServiceServer`.
- **To test the "Magic Suggest" button in the UI**: Please replace the placeholder key in `src/main/resources/application.properties` with a valid OpenAI API key before running the application.

---

## API Documentation: AI Endpoint

**Endpoint**: `POST /api/tasks/suggest`

This endpoint accepts a raw string of text and uses an LLM to extract the task intent, mapping it to the internal `Task` schema. It returns the suggested task without saving it to the database, allowing the client to review or modify the data before submitting it to the standard `POST /api/tasks` creation endpoint.

**Example Request:**
```json
{
  "rawText": "Need to finish the Eulerity project by next Friday, high priority"
}
```

**Example Response:**
```json
{
  "id": null,
  "title": "Finish Eulerity project",
  "description": "Complete the take-home assessment",
  "dueDate": "2026-05-15",
  "priority": "HIGH",
  "status": "TODO"
}
```

---
## Agentic Debugging & Deliberate Choices

Throughout the development process, I actively guided and collaborated with the AI agent, treating it as an engineering partner rather than a simple code generator. Below are key examples of this collaboration:

1. **Upfront Architectural Planning:** Rather than allowing the AI to generate a default, flat directory structure, I explicitly directed the model from the very first prompts to organize the application using standard packages (`domain`, `service`, `controller`, and `exception`). This ensured a scalable, maintainable enterprise pattern from line one.
2. **Collaborative Dependency Debugging:** Early in the build process, the application failed to compile due to missing `Jackson` and `RestTemplateBuilder` symbols. I worked with the AI to diagnose that the `spring-boot-starter-web` dependency was failing to resolve properly. I then took the initiative to downgrade the Spring Boot version to a stable `3.4.1`, successfully restoring the build and resolving the transitive dependency issues.
3. **Pushing Back on Incomplete UI Generation:** After building the backend `TaskController` with complete CRUD capabilities, the AI generated a frontend `index.html` file that only supported viewing and creating tasks. I pushed back, pointing out that the Edit (`PUT`) and Delete (`DELETE`) functionality was missing, and directed the AI to rewrite the UI to consume the full API.
4. **Proactive Server-Side Validation:** Once the UI was functioning, the AI suggested adding server-side validation (`@NotBlank`, `@Valid`). I immediately accepted and implemented this architectural advice, recognizing that relying solely on frontend HTML5 `required` attributes is a security anti-pattern that leaves the API vulnerable to malformed requests.
5. **API Routing Convention:** The project requirements listed endpoints starting with `/tasks`. I deliberately chose to prefix these with `/api/tasks` (e.g., `/api/tasks/{id}`) to follow standard RESTful enterprise conventions, separating backend data routes from the frontend static asset serving.
