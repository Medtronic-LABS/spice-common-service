# Common Service

## Overview
The Common Service is a core module that provides shared functionality, utilities, and components used across the MDT Labs platform. It serves as a foundation for other microservices by providing common DTOs, entities, utilities, and reusable components.

## Technologies Used
- Java 21
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- Redis
- JWT for Authentication
- Maven
- JUnit 5 for Testing
- JaCoCo for Code Coverage
- Lombok
- ModelMapper
- Jackson
- Apache Commons Lang3

## Project Structure
```
common-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/mdtlabs/coreplatform/commonservice/
│   │   │       ├── common/
│   │   │       │   ├── annotations/    # Custom annotations
│   │   │       │   ├── aspects/        # AOP aspects
│   │   │       │   ├── audit/         # Audit related components
│   │   │       │   ├── contexts/      # Context holders
│   │   │       │   ├── controller/    # REST controllers
│   │   │       │   ├── domain/        # Domain models
│   │   │       │   ├── exception/     # Custom exceptions
│   │   │       │   ├── listeners/     # Event listeners
│   │   │       │   ├── logger/        # Logging utilities
│   │   │       │   ├── message/       # Message handling
│   │   │       │   ├── model/         # Data models
│   │   │       │   ├── repository/    # Data repositories
│   │   │       │   ├── service/       # Service implementations
│   │   │       │   └── util/          # Utility classes
│   │   │       ├── apiinterface/      # API interfaces
│   │   │       └── CommonServiceApplication.java
│   │   └── resources/
│   └── test/                          # Test classes
└── pom.xml
```

## Prerequisites
- Java 21 or higher
- Maven 3.6 or higher
- Redis server
- Access to required databases

## Build Instructions
1. Clone the repository
2. Navigate to the common-service directory
3. Run the build:
```bash
mvn clean install
```

## Configuration
The service requires the following configurations:

### Database Configuration
- Configure database connection properties in application.properties/yml
- Required database schemas and tables

### Redis Configuration
- Redis server connection details
- Cache configuration

### Security Configuration
- JWT secret key
- Token expiration settings
- Security rules and permissions

## Key Components

### Authentication
- `AuthenticationFilter.java`: Handles JWT token validation and authentication
- Custom security configurations for API protection

### Common Utilities
- `CommonUtil.java`: General utility methods
- `OrganizationUtil.java`: Organization-specific utilities
- `MessageValidator.java`: Message validation utilities

### Constants and Configuration
- `Constants.java`: System-wide constants
- `FieldConstants.java`: Field-level constants
- `TableConstants.java`: Database table constants
- `ErrorConstants.java`: Error message constants

### Data Models
- Common DTOs and entities
- Audit models
- Domain models

## Integration Points
- Redis for caching
- Database for persistence
- Other microservices through REST APIs
- Event listeners for system events

## Testing
The project uses JUnit 5 for testing and JaCoCo for code coverage.

### Running Tests
```bash
mvn test
```

### Code Coverage
```bash
mvn verify
```
Coverage reports will be generated in the target directory.

## Security
- JWT-based authentication
- Role-based access control
- Secure password handling
- Input validation and sanitization

## Error Handling
- Custom exception classes
- Global exception handling
- Standardized error responses

## Contributing

Contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first; commits are signed off under the DCO.
1. Follow the existing code style and patterns
2. Write unit tests for new features
3. Update documentation as needed
4. Submit pull requests with clear descriptions

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

## Support
For support and questions, please contact the MDT Labs team. 
## Releases and building

- **Build and install locally** (what the other services need):
  `mvn clean install`. This installs `com.mdtlabs.coreplatform:common-service:0.0.2-SNAPSHOT` into your local Maven repository, which is the version the services depend on today.
- **Versioned releases:** pushing a tag such as `v0.1.0` runs the Release workflow. It builds and tests with that version, publishes the jar to this repository's GitHub Packages, and attaches the jar and pom to a GitHub release. GitHub Packages needs a token even for public repositories, so building from source is the route for outside contributors.
