# Java 25 Modernization - Quick Start Guide

## 🚀 Quick Reference

This guide provides a condensed checklist for executing the modernization plan.

## Prerequisites

- ✅ Java 25 JDK installed
- ✅ Maven 3.9+ installed
- ✅ Git repository backed up
- ✅ IDE updated (IntelliJ IDEA 2024.3+ or Eclipse 2024-12+)

## Step-by-Step Execution

### Step 1: Create Feature Branch (2 minutes)

```bash
git checkout -b feature/java-25-spring-boot-3-modernization
git push -u origin feature/java-25-spring-boot-3-modernization
```

### Step 2: Update pom.xml (15 minutes)

#### 2.1 Update Properties Section

```xml
<properties>
    <java.version>25</java.version>
    <spring-boot.version>3.4.1</spring-boot.version>
    <junit.jupiter.version>5.11.4</junit.jupiter.version>
    <testcontainers.version>1.20.4</testcontainers.version>
    <selenium.version>4.26.0</selenium.version>
    <playwright.version>1.49.0</playwright.version>
</properties>
```

#### 2.2 Replace MySQL Connector Dependency

**Find and replace:**
```xml
<!-- OLD -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- NEW -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### 2.3 Update dependencyManagement Section

```xml
<dependency>
    <groupId>software.amazon.awssdk</groupId>
    <artifactId>bom</artifactId>
    <version>2.29.29</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
<dependency>
    <groupId>org.webjars</groupId>
    <artifactId>bootstrap</artifactId>
    <version>5.3.3</version>
</dependency>
<dependency>
    <groupId>org.webjars</groupId>
    <artifactId>font-awesome</artifactId>
    <version>6.7.1</version>
</dependency>
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.1.0</version>
</dependency>
```

#### 2.4 Update Maven Plugins

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.13.0</version>
    <configuration>
        <source>${java.version}</source>
        <target>${java.version}</target>
        <release>${java.version}</release>
    </configuration>
</plugin>
<plugin>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.5.2</version>
</plugin>
<plugin>
    <artifactId>maven-failsafe-plugin</artifactId>
    <version>3.5.2</version>
</plugin>
```

### Step 3: Migrate javax → jakarta (10 minutes)

#### 3.1 Update Hero.java

**File:** `src/main/java/com/github/sparsick/testcontainerspringboot/hero/universum/Hero.java`

```java
// REPLACE these imports:
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

// WITH:
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
```

#### 3.2 Update HeroClassicJpaRepository.java

**File:** `src/main/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroClassicJpaRepository.java`

```java
// REPLACE these imports:
import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

// WITH:
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
```

### Step 4: Update Configuration (5 minutes)

#### 4.1 Update application.properties

**File:** `src/main/resources/application.properties`

```properties
# REMOVE or UPDATE this line:
# spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect

# Spring Boot 3 auto-detects MySQL version, so you can remove it entirely
# OR update to:
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

### Step 5: Compile and Test (10 minutes)

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Run integration tests
mvn verify
```

### Step 6: Optional Code Modernization (30 minutes)

#### 6.1 Convert NewHeroModel to Record (Optional)

**File:** `src/main/java/com/github/sparsick/testcontainerspringboot/hero/universum/NewHeroModel.java`

```java
// Convert from class to record
public record NewHeroModel(
    String name,
    String city,
    ComicUniversum universum
) {
    public Hero getHero() {
        return new Hero(name, city, universum);
    }
}
```

#### 6.2 Modernize HeroRestController (Optional)

**File:** `src/main/java/com/github/sparsick/testcontainerspringboot/hero/universum/HeroRestController.java`

```java
// Update null check
public Iterable<Hero> allHeros(String searchCriteria) {
    if (searchCriteria == null || searchCriteria.isBlank()) {  // Use isBlank() instead of equals("")
        return heroRepository.findAll();
    }
    return heroRepository.findHerosBySearchCriteria(searchCriteria);
}
```

### Step 7: Verify Application (10 minutes)

```bash
# Start the application
mvn spring-boot:run

# Test endpoints
curl http://localhost:8080/hero
curl http://localhost:8080/heros
curl http://localhost:8080/actuator/health
```

### Step 8: Update Documentation (10 minutes)

Update README.md with new versions:

```markdown
## Technology Stack

- Java 25
- Spring Boot 3.4.1
- JUnit 5.11.4
- Testcontainers 1.20.4
- MySQL Connector/J 9.1.0
- Selenium 4.26.0
- Playwright 1.49.0
```

## Common Issues & Solutions

### Issue 1: Compilation Errors

**Problem:** `package javax.persistence does not exist`

**Solution:** Ensure all `javax.*` imports are changed to `jakarta.*`

```bash
# Quick find and replace (use with caution)
find src -name "*.java" -type f -exec sed -i '' 's/import javax.persistence/import jakarta.persistence/g' {} +
find src -name "*.java" -type f -exec sed -i '' 's/import javax.annotation/import jakarta.annotation/g' {} +
find src -name "*.java" -type f -exec sed -i '' 's/import javax.transaction/import jakarta.transaction/g' {} +
```

### Issue 2: MySQL Connection Errors

**Problem:** `No suitable driver found for jdbc:mysql`

**Solution:** Verify MySQL connector dependency is updated to `mysql-connector-j`

### Issue 3: Hibernate Dialect Warning

**Problem:** `HHH000400: Using dialect: org.hibernate.dialect.MySQL8Dialect`

**Solution:** Remove or update the dialect property in application.properties

### Issue 4: Test Failures

**Problem:** Testcontainers tests fail

**Solution:** 
1. Ensure Docker is running
2. Update Testcontainers version to 1.20.4
3. Check test configuration for deprecated APIs

## Verification Checklist

- [ ] All files compile without errors
- [ ] No deprecation warnings
- [ ] All unit tests pass (`mvn test`)
- [ ] All integration tests pass (`mvn verify`)
- [ ] Application starts successfully
- [ ] All REST endpoints respond correctly
- [ ] Database operations work
- [ ] Actuator endpoints accessible
- [ ] No performance degradation

## Rollback Procedure

If issues occur:

```bash
# Discard all changes
git reset --hard HEAD
git clean -fd

# Or revert to specific commit
git revert <commit-hash>

# Or delete feature branch and start over
git checkout main
git branch -D feature/java-25-spring-boot-3-modernization
```

## Performance Benchmarks

Run these before and after modernization:

```bash
# Startup time
time mvn spring-boot:run

# Build time
time mvn clean install

# Test execution time
time mvn test
```

## IDE Configuration

### IntelliJ IDEA

1. **File → Project Structure → Project**
   - SDK: Java 25
   - Language Level: 25

2. **File → Settings → Build, Execution, Deployment → Compiler → Java Compiler**
   - Target bytecode version: 25

3. **Reload Maven Project**
   - Right-click on pom.xml → Maven → Reload Project

### Eclipse

1. **Project → Properties → Java Build Path**
   - Libraries → Add Library → JRE System Library → Java 25

2. **Project → Properties → Java Compiler**
   - Compiler compliance level: 25

3. **Right-click on project → Maven → Update Project**

## Git Commit Strategy

```bash
# Commit 1: Update dependencies
git add pom.xml
git commit -m "chore: upgrade to Java 25 and Spring Boot 3.4.1"

# Commit 2: Migrate namespace
git add src/main/java/
git commit -m "refactor: migrate javax to jakarta namespace"

# Commit 3: Update configuration
git add src/main/resources/
git commit -m "chore: update application properties for Spring Boot 3"

# Commit 4: Code modernization (optional)
git add src/main/java/
git commit -m "refactor: modernize code with Java 25 features"

# Commit 5: Update documentation
git add README.md MODERNIZATION_PLAN.md
git commit -m "docs: update documentation for Java 25 migration"
```

## Next Steps After Completion

1. Create Pull Request
2. Request code review
3. Run CI/CD pipeline
4. Deploy to staging environment
5. Perform smoke tests
6. Deploy to production
7. Monitor application metrics

## Support Resources

- [Spring Boot 3 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [Jakarta EE 9 Documentation](https://jakarta.ee/specifications/platform/9/)
- [Java 25 Release Notes](https://openjdk.org/projects/jdk/25/)
- [Testcontainers Documentation](https://www.testcontainers.org/)

## Estimated Time

- **Minimum (Core Changes Only)**: 45-60 minutes
- **With Optional Modernization**: 90-120 minutes
- **Including Testing & Documentation**: 2-3 hours

## Success Criteria

✅ Application compiles with Java 25  
✅ All tests pass  
✅ Application starts successfully  
✅ All endpoints functional  
✅ No performance degradation  
✅ Documentation updated  

---

**Last Updated:** 2026-05-01  
**Version:** 1.0  
**Status:** Ready for Implementation