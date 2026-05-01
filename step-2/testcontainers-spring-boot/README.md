# Testcontainers Integration in a Spring Boot Application

[![MavenBuild](https://github.com/sparsick/testcontainers-spring-boot/actions/workflows/build.yml/badge.svg)](https://github.com/sparsick/testcontainers-spring-boot/actions/workflows/build.yml)

This repository shows some samples how to integrate Testcontainers in JUnit5 tests in Spring Boot context.

It is the base for several [blog posts](https://blog.sandra-parsick.de/tags/testcontainers/).

## Technology Stack

- **Java**: 25
- **Spring Boot**: 3.4.1
- **JUnit Jupiter**: 5.11.4
- **Testcontainers**: 1.20.4
- **MySQL Connector/J**: 9.1.0
- **Selenium**: 4.26.0
- **Playwright**: 1.49.0
- **AWS SDK**: 2.29.29

## Show Cases

It exists samples for following use cases:

### Relational Database Integration
- [HeroClassicJDBCRepositoryIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroClassicJDBCRepositoryIT.java)
- [HeroClassicJpaRepositoryIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroClassicJpaRepositoryIT.java)
- [HeroClassicJpaRepositoryReuseDatabaseIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroClassicJpaRepositoryReuseDatabaseIT.java)\
- [HeroSpringDataJpaRepositoryIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroSpringDataJpaRepositoryIT.java)
- [HeroSpringDataJpaRepositoryReuseDatabaseIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroSpringDataJpaRepositoryReuseDatabaseIT.java)
- [HeroRestControllerIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroRestControllerIT.java)


### UI Tests
- [HeroStartPagePlaywrightIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroStartPagePlaywrightIT.java)
- [HeroStartPageSeleniumIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroStartPageSeleniumIT.java)

### Test with AWS S3 Database Integration / Localstack
- [HeroS3RepositoryIT](https://github.com/sparsick/testcontainers-spring-boot/blob/master/src/test/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroS3RepositoryIT.java)

## Running the Application

### Option 1: Docker (Recommended - No Java/Maven Required)

The easiest way to run the application is using Docker Compose:

```shell
docker-compose up --build
```

This will:
- Build the application using Java 25 and Maven (in a container)
- Start MySQL database
- Start the Spring Boot application
- Connect everything together

Access the application at: `http://localhost:8080/hero`

Stop the application:
```shell
docker-compose down
```

For detailed Docker instructions, see [DOCKER_GUIDE.md](DOCKER_GUIDE.md)

### Option 2: Local Development (Requires Java 25 & Maven)

If you have Java 25 and Maven installed locally:

**Step 1: Start MySQL**
```shell
docker run --name my-sql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=my-secret-pw -e MYSQL_DATABASE=test -e MYSQL_USER=user -e MYSQL_PASSWORD=pwd -d mysql:8.0
```

**Step 2: Run the application**
```shell
mvn spring-boot:run
```

**Step 3: Access the application**
- Web Interface: `http://localhost:8080/hero`
- REST API: `http://localhost:8080/heros`
- Health Check: `http://localhost:8080/actuator/health`

