# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot multi-module Maven project for a collection management system with AI capabilities (AI calls, AI SMS, quality inspection, etc.). The project follows a layered architecture pattern with clear separation of concerns across modules.

## Build and Development Commands

### Building the Project
```bash
# Build all modules from root
mvn clean install

# Build specific module
mvn clean install -pl collectioncore -am

# Skip tests during build
mvn clean install -DskipTests

# Package the application
mvn clean package
```

### Running Tests
```bash
# Run all tests
mvn test

# Run tests for specific module
mvn test -pl collectioncore-application-service

# Run a single test class
mvn test -Dtest=AiSmsRecordServiceTest

# Run a single test method
mvn test -Dtest=AiSmsRecordServiceTest#testMethodName
```

### Running the Application
```bash
# Run from the collectioncore module
cd collectioncore
mvn spring-boot:run

# Or run the packaged JAR
java -jar collectioncore/target/${jar.name}.jar
```

## Module Architecture

The project is organized into 7 Maven modules with specific responsibilities:

### 1. **collectioncore-common**
- **Purpose**: Shared DTOs, request/response objects, enums, and common utilities
- **Key packages**:
  - `cn.caijiajia.collectioncore.common.req` - Request objects
  - `cn.caijiajia.collectioncore.common.resp` - Response objects
  - `cn.caijiajia.collectioncore.common.enums` - Enumerations
- **Dependencies**: Minimal (Lombok, Swagger annotations, Hibernate Validator)

### 2. **collectioncore-domain**
- **Purpose**: Domain models (Business Objects), domain constants, domain enums, and business exceptions
- **Key packages**:
  - `cn.caijiajia.collectioncore.domain.bo` - Business Objects
  - `cn.caijiajia.collectioncore.domain.constants` - Domain constants
  - `cn.caijiajia.collectioncore.domain.enums` - Domain-specific enumerations
  - `cn.caijiajia.collectioncore.domain.exception` - Business exceptions
- **Dependencies**: collectioncore-common, collectioncore-infrastructure

### 3. **collectioncore-infrastructure**
- **Purpose**: Data access layer with MyBatis mappers and POJOs (database entities)
- **Key packages**:
  - `cn.caijiajia.collectioncore.infrastructure.repository.mapper` - MyBatis mappers for MySQL
  - `cn.caijiajia.collectioncore.infrastructure.repository.pgsql` - MyBatis mappers for PostgreSQL
  - `cn.caijiajia.collectioncore.infrastructure.repository.aicc` - MyBatis mappers for AICC database
  - `cn.caijiajia.collectioncore.infrastructure.repository.pojo` - Database entity POJOs
- **Note**: Contains XML mapper files in resources

### 4. **collectioncore-application-service**
- **Purpose**: Application services, repositories (domain logic), business processes, and Feign client wrappers
- **Key packages**:
  - `cn.caijiajia.collectioncore.service` - Business services (organized by domain: aicall, aisms, aibot, quality, etc.)
  - `cn.caijiajia.collectioncore.repository` - Repository pattern implementations (bridge between domain and infrastructure)
  - `cn.caijiajia.collectioncore.process` - Business process orchestration
  - `cn.caijiajia.collectioncore.delegator` - External service delegators
  - `cn.caijiajia.collectioncore.consumer` - Message queue consumers
  - `cn.caijiajia.collectioncore.producer` - Message queue producers
  - `cn.caijiajia.collectioncore.config` - Configuration classes
  - `cn.caijiajia.collectioncore.config.structmap` - MapStruct mappers for object conversion
- **Dependencies**: collectioncore-domain, collectioncore-common, multiple Feign clients
- **Important**: Uses MapStruct for object mapping with Lombok integration (configured in pom.xml)

### 5. **collectioncore-feignclient**
- **Purpose**: Feign client interfaces to expose this service to other services
- **Note**: This module is consumed by other microservices

### 6. **collectioncore-dataintegration**
- **Purpose**: Data integration layer, external API controllers, and data transformation
- **Key packages**:
  - `cn.caijiajia.collectioncore.dataintegration.controller` - Integration endpoints
  - `cn.caijiajia.collectioncore.dataintegration.service` - Integration services
  - `cn.caijiajia.collectioncore.dataintegration.mapper` - Data mapping
  - `cn.caijiajia.collectioncore.dataintegration.pojo` - Integration POJOs

### 7. **collectioncore** (Main Module)
- **Purpose**: Application entry point, REST controllers, scheduled jobs, and configuration
- **Key packages**:
  - `cn.caijiajia.collectioncore.controller` - REST API controllers (organized by domain)
  - `cn.caijiajia.collectioncore.job` - Scheduled jobs
  - `cn.caijiajia.collectioncore.intercepter` - HTTP interceptors
  - `cn.caijiajia.collectioncore.context` - Request context utilities
  - `cn.caijiajia.collectioncore.annotation` - Custom annotations
- **Main Class**: `cn.caijiajia.collectioncore.Application`
- **Dependencies**: collectioncore-application-service, collectioncore-dataintegration

## Key Architectural Patterns

### Repository Pattern
The project uses a **Repository pattern** in `collectioncore-application-service`:
- **Repository classes** (e.g., `AiTimbreRepository`) contain domain logic and orchestrate MyBatis Mapper calls
- They handle transactions, business validations, and complex queries
- Located in `collectioncore-application-service/src/main/java/cn/caijiajia/collectioncore/repository`

### Data Access Pattern
- **Mappers** are MyBatis interfaces in `collectioncore-infrastructure` that map to XML files
- **POJOs** are database entity classes with table mappings
- **BOs (Business Objects)** are domain models in `collectioncore-domain`
- Use **MapStruct** to convert between POJOs, BOs, and DTOs

### Multi-Database Configuration
The application connects to **three databases**:
1. **MySQL (collectioncore)** - Main database, uses Vault for credentials
2. **PostgreSQL (workphone)** - Work phone data
3. **MySQL (aicc)** - AI call center database

Each database has its own:
- DataSource bean (e.g., `dataSource`, `dataSourcePgSqlWorkPhone`, `aiccDataSource`)
- Transaction manager (e.g., `transactionManager`, `pgSqlWorkPhone`, `aiccTransaction`)
- MyBatis SqlSession (e.g., `sqlSession`, `sqlSessionPgSqlWorkPhone`, `aiccSqlSession`)

**Important for Transactions**: Always specify the correct transaction manager:
```java
@Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
```

### Service Organization
Services are organized by business domain:
- `service/aicall` - AI call related services
- `service/aisms` - AI SMS services
- `service/aibot` - AI bot/robot services
- `service/quality` - Quality inspection services
- `service/predictcall` - Predictive call services
- `service/cycle` - Cycle/recurring process services
- `service/workphone` - Work phone services

## Technology Stack

- **Spring Boot**: 2.0.6.RELEASE (older version, be mindful of compatibility)
- **Spring Cloud**: Service discovery with Eureka (`@EnableDiscoveryClient`)
- **Feign**: For inter-service communication (`@EnableFeignClients`)
- **MyBatis**: Data persistence with PageHelper for pagination
- **MapStruct**: 1.4.1.Final for object mapping
- **Lombok**: For boilerplate reduction
- **PostgreSQL**: 42.2.5
- **RabbitMQ**: Message queue (auto-configuration excluded in main class)
- **Testing**: JUnit 4, JUnit Jupiter, Mockito, PowerMock, AssertJ

## Important Development Notes

### MapStruct Configuration
MapStruct annotation processors are configured in `collectioncore-application-service/pom.xml`. When adding new mappers:
1. Create interface in `config/structmap` package
2. Annotate with `@Mapper(componentModel = "spring")`
3. Maven will generate implementation classes
4. Rebuild the module: `mvn clean compile -pl collectioncore-application-service`

### Transaction Management
- Always specify `transactionManager` explicitly in `@Transactional`
- Use `rollbackFor = Exception.class` for comprehensive rollback coverage
- Check which database you're working with and use the correct transaction manager

### Pagination
Uses PageHelper for pagination:
```java
PageHelper.startPage(pageNum, pageSize);
List<Entity> results = mapper.selectByPage(...);
return new PageInfo<>(results);
```

### Feign Clients
- Multiple external services are integrated via Feign clients (see parent pom.xml dependencies)
- Feign clients include: aibotengine, fundgw, personas, collectionengine, loancore, etc.
- Component scan is set to `cn.caijiajia` and Feign clients scan `cn.sunline`

### Thread Local Context
Use `ParameterThreadLocal` to access current user context:
```java
String operator = ParameterThreadLocal.getName();
String operatorId = ParameterThreadLocal.getUid();
```

### Test Configuration
- Test failures are configured to be ignored: `<testFailureIgnore>true</testFailureIgnore>`
- This is for CI/CD purposes but should be addressed properly
- Write tests in respective module's `src/test/java`

## Common Workflows

### Adding a New Feature
1. Define request/response DTOs in `collectioncore-common`
2. Create/update domain BOs in `collectioncore-domain`
3. Add/update Mapper interfaces and XMLs in `collectioncore-infrastructure`
4. Implement Repository logic in `collectioncore-application-service/repository`
5. Implement Service logic in `collectioncore-application-service/service`
6. Add Controller endpoint in `collectioncore/controller`
7. Create MapStruct mapper if needed for object conversion

### Working with Multiple Databases
1. Identify which database the entity belongs to by checking the Mapper package:
   - `infrastructure.repository.mapper.*` → MySQL (collectioncore)
   - `infrastructure.repository.pgsql.*` → PostgreSQL (workphone)
   - `infrastructure.repository.aicc.*` → MySQL (aicc)
2. Use the corresponding transaction manager in service methods
3. Ensure MyBatis basePackage configuration matches in application.properties

### MyBatis Mapper Location
- Mapper interfaces: `collectioncore-infrastructure/src/main/java/.../mapper/`
- Mapper XMLs: `collectioncore-infrastructure/src/main/resources/mapper/`
- Keep interface and XML file names consistent (e.g., `AiTimbreInfoMapper.java` and `AiTimbreInfoMapper.xml`)
