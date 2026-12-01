# Technologies and justification

| Concern | Choice | Justification |
|---|---|---|
| Language | Java 25 (LTS) | Strong typing; classes/interfaces/inheritance map directly to the UML |
| Framework | Spring Boot 3.5.16 (Web MVC) | Standard layered structure, embedded server, fast setup |
| Persistence | Spring Data JPA + Hibernate | Maps class-diagram entities to tables, incl. Opportunity inheritance |
| Database | H2 (file mode), PostgreSQL possible | No installation, same relational model |
| UI | Thymeleaf + Bootstrap | Server-side pages integrated with Spring MVC |
| Security | Spring Security + BCrypt | Authentication and role-based access |
| Validation | Jakarta Bean Validation | Annotation-based input validation |
| Build | Maven | One command to build and run |
| Tests | JUnit 5 (+ Mockito) | Unit tests for formulas and rule evaluators |
| Tools | Git, IntelliJ/VS Code, draw.io/PlantUML | Shared repo and diagrams |
