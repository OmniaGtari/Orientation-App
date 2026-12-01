# Software architecture

**Style:** 3-tier layered client-server (browser / Spring Boot app in layers controllers-services-repositories / relational DB).
A layer only calls the layer directly below it.

## Justification
1. Logic (rule evaluation, scoring) is separated from interface and data -> supports NFR-6 and NFR-7.
2. 7 members and 7 days: layers and modules give clear ownership and parallel work.
3. Testability: services can be tested without web server or database thanks to the repository layer.
4. Why not microservices/SOA: small system, deployed once, no independent scaling needs.
   A modular monolith keeps the option to split later.
