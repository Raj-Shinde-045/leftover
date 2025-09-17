# Leftover Recipe App

A full-stack web application that helps users find recipe suggestions based on leftover ingredients they have available.

## Project Structure

```
leftover-recipe-app/
├── src/                          # Java Spring Boot API
│   ├── main/
│   │   ├── java/com/leftoverrecipe/api/
│   │   │   ├── controller/       # REST API endpoints
│   │   │   ├── service/          # Business logic layer
│   │   │   ├── repository/       # Data access layer
│   │   │   ├── model/            # Entity classes and DTOs
│   │   │   ├── config/           # Spring configuration
│   │   │   └── LeftoverRecipeApiApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                     # Java tests
├── frontend/                     # React frontend
│   ├── src/
│   │   ├── components/           # Reusable React components
│   │   ├── pages/                # Route-level components
│   │   ├── services/             # API communication
│   │   ├── hooks/                # Custom React hooks
│   │   ├── utils/                # Helper functions
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── package.json
│   ├── vite.config.js
│   └── tailwind.config.js
└── pom.xml                       # Maven configuration
```

## Technology Stack

### Backend (Java API)
- Spring Boot 3.x
- Spring Web (REST API)
- Spring Data JPA
- H2 Database (development)
- Maven

### Frontend
- React 18
- Vite (build tool)
- Tailwind CSS
- React Router
- Axios
- React Query

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 18 or higher
- Maven 3.6 or higher

### Running the Application

#### Backend (Java API)
```bash
# Run the Spring Boot application
mvn spring-boot:run

# The API will be available at http://localhost:8080
# H2 Console available at http://localhost:8080/h2-console
```

#### Frontend (React)
```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev

# The frontend will be available at http://localhost:3000
```

## Development

The project is set up with:
- CORS configuration for frontend-backend communication
- Proxy configuration in Vite for API calls
- Tailwind CSS with custom component classes
- ESLint configuration for code quality
- Maven project structure following Spring Boot conventions

## Next Steps

1. Implement Spring Boot application configuration (Task 2.1)
2. Create data models and JPA entities (Task 2.2)
3. Set up repository interfaces (Task 2.3)
4. Build the recipe matching services (Task 3.x)
5. Implement REST API controllers (Task 4.x)
6. Develop React components (Task 6.x and beyond)