Architectural Constraints (MANDATORY)
Layered Architecture (Strict)

The project is a multi-module Maven project:

fst-center
├── fst-center-domain
├── fst-center-application
├── fst-center-infrastructure
└── fst-center-web

Layer Rules
Domain Layer

JPA entities

Business rules & invariants

NO JSF

NO DTOs

NO repositories

NO queries

Application Layer

Application services (use cases)

Transaction boundaries

Repository interfaces (ports)

DTO definitions

Filtering/search contracts

NO JPA implementation

NO JSF

Infrastructure Layer

JPA repository implementations

JPQL / Criteria API

Persistence configuration

Technical optimizations

Web Layer

JSF pages (Facelets)

Backing beans

DTO usage only

UI state & filtering state

NO entities

NO repositories

NO business logic
