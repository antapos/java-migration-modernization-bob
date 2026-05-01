# Java 25 & Spring Boot 3.x Modernization Plan

## Executive Summary

This document outlines the comprehensive modernization plan for the Testcontainers Spring Boot application, upgrading from:
- **Java 17 → Java 25**
- **Spring Boot 2.7.5 → Spring Boot 3.4.x** (latest stable)
- **javax.* → jakarta.*** namespace migration
- **All dependencies → Latest stable versions**
- **Code patterns → Modern Java 25 features**

## Current State Analysis

### Dependencies Requiring Updates

| Component | Current Version | Target Version | Priority |
|-----------|----------------|----------------|----------|
| Java | 17 | 25 | Critical |
| Spring Boot | 2.7.5 | 3.4.x | Critical |
| JUnit Jupiter | 5.7.0 | 5.11.x | High |
| Testcontainers | 1.17.6 | 1.20.x | High |
| MySQL Connector | mysql-connector-java 8.0.30 | mysql-connector-j 9.1.x | Critical |
| Selenium | 4.6.0 | 4.26.x | Medium |
| Playwright | 1.28.0 | 1.49.x | Medium |
| AWS SDK | 2.18.23 | 2.29.x | Medium |
| Maven Compiler | 3.10.1 | 3.13.0 | High |
| Maven Surefire | 3.0.0-M7 | 3.5.2 | High |
| Maven Failsafe | 3.0.0-M7 | 3.5.2 | High |
| Bootstrap | 4.5.3 | 5.3.3 | Low |
| Font Awesome | 6.2.0 | 6.7.1 | Low |

### Code Migration Requirements

#### Namespace Migration (javax → jakarta)

**Files requiring changes:**

1. **Hero.java**
   - `javax.persistence.Entity` → `jakarta.persistence.Entity`
   - `javax.persistence.GeneratedValue` → `jakarta.persistence.GeneratedValue`
   - `javax.persistence.Id` → `jakarta.persistence.Id`

2. **HeroClassicJpaRepository.java**
   - `javax.annotation.PostConstruct` → `jakarta.annotation.PostConstruct`
   - `javax.persistence.EntityManager` → `jakarta.persistence.EntityManager`
   - `javax.persistence.PersistenceContext` → `jakarta.persistence.PersistenceContext`
   - `javax.transaction.Transactional` → `jakarta.transaction.Transactional`

3. **HeroClassicJDBCRepository.java**
   - `javax.sql.DataSource` → No change needed (already Jakarta compatible)

## Modernization Strategy

### Phase 1: Dependency Updates (Critical Path)

#### 1.1 Update pom.xml Properties

```xml
<properties>
    <java.version>25</java.version>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <spring-boot.version>3.4.1</spring-boot.version>
    <junit.jupiter.version>5.11.4</junit.jupiter.version>
    <testcontainers.version>1.20.4</testcontainers.version>
    <selenium.version>4.26.0</selenium.version>
    <playwright.version>1.49.0</playwright.version>
</properties>
```

#### 1.2 Update MySQL Connector Dependency

**Replace:**
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <scope>runtime</scope>
</dependency>
```

**With:**
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### 1.3 Update Dependency Management Versions

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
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
    </dependencies>
</dependencyManagement>
```

#### 1.4 Update Maven Plugins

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

### Phase 2: Namespace Migration (javax → jakarta)

#### 2.1 Hero.java Migration

**Before:**
```java
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
```

**After:**
```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
```

#### 2.2 HeroClassicJpaRepository.java Migration

**Before:**
```java
import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
```

**After:**
```java
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
```

### Phase 3: Configuration Updates

#### 3.1 application.properties Updates

**Current:**
```properties
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

**Updated for Spring Boot 3:**
```properties
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

**Note:** Spring Boot 3 with Hibernate 6 auto-detects MySQL version, so this can be removed entirely.

### Phase 4: Code Modernization (Java 25 Features)

#### 4.1 Convert NewHeroModel to Record

**Current class-based approach:**
```java
public class NewHeroModel {
    private String name;
    private String city;
    private ComicUniversum universum;
    
    // getters, setters, equals, hashCode, toString
}
```

**Modern record approach:**
```java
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

#### 4.2 Modernize HeroRestController with Pattern Matching

**Current:**
```java
public Iterable<Hero> allHeros(String searchCriteria) {
    if (searchCriteria == null || searchCriteria.equals("")) {
        return heroRepository.findAll();
    }
    return heroRepository.findHerosBySearchCriteria(searchCriteria);
}
```

**Modern with enhanced null checks:**
```java
public Iterable<Hero> allHeros(String searchCriteria) {
    if (searchCriteria == null || searchCriteria.isBlank()) {
        return heroRepository.findAll();
    }
    return heroRepository.findHerosBySearchCriteria(searchCriteria);
}
```

#### 4.3 Enhance ComicUniversum Enum

**Consider adding:**
```java
public enum ComicUniversum {
    MARVEL("Marvel"),
    DC_COMICS("DC Comic");

    private final String displayName;

    ComicUniversum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
    
    // Modern: Add stream-friendly methods
    public static ComicUniversum fromDisplayName(String displayName) {
        return Arrays.stream(values())
            .filter(u -> u.displayName.equalsIgnoreCase(displayName))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown universum: " + displayName));
    }
}
```

#### 4.4 Modernize Hero Entity

**Consider adding:**
- Builder pattern for easier object creation
- Validation annotations
- Better encapsulation

```java
@Entity
public class Hero implements Serializable {
    
    @Id
    @GeneratedValue
    private Long id;

    private String name;
    private String city;
    private ComicUniversum universum;

    // Constructors remain the same
    
    // Consider adding a builder for complex scenarios
    public static HeroBuilder builder() {
        return new HeroBuilder();
    }
    
    public static class HeroBuilder {
        private String name;
        private String city;
        private ComicUniversum universum;
        
        public HeroBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public HeroBuilder city(String city) {
            this.city = city;
            return this;
        }
        
        public HeroBuilder universum(ComicUniversum universum) {
            this.universum = universum;
            return this;
        }
        
        public Hero build() {
            return new Hero(name, city, universum);
        }
    }
}
```

### Phase 5: Testing & Validation

#### 5.1 Compilation Testing
- Verify all files compile with Java 25
- Check for any deprecation warnings
- Ensure all tests pass

#### 5.2 Integration Testing
- Test database connectivity with new MySQL connector
- Verify Testcontainers work with updated versions
- Test UI with updated Selenium/Playwright
- Verify AWS S3 integration with updated SDK

#### 5.3 Runtime Testing
- Start application and verify all endpoints
- Test CRUD operations
- Verify Thymeleaf templates render correctly
- Check actuator endpoints

## Breaking Changes & Migration Notes

### Spring Boot 2.x → 3.x Breaking Changes

1. **Namespace Migration**: All `javax.*` packages → `jakarta.*`
2. **Hibernate 6**: New dialect naming convention
3. **Spring Security**: If added later, significant API changes
4. **Actuator**: Some endpoint paths changed
5. **Configuration Properties**: Some property names changed

### Java 17 → 25 Considerations

1. **Preview Features**: Java 25 may have preview features that require `--enable-preview`
2. **Deprecations**: Some APIs deprecated in Java 17-24 may be removed
3. **Performance**: Improved GC and runtime performance
4. **New APIs**: Virtual threads, pattern matching, records enhancements

## Recommended Execution Order

1. ✅ **Create backup branch**
2. ✅ **Update pom.xml dependencies** (Phase 1)
3. ✅ **Migrate javax → jakarta imports** (Phase 2)
4. ✅ **Update application.properties** (Phase 3)
5. ✅ **Compile and fix any errors**
6. ✅ **Run tests and fix failures**
7. ✅ **Modernize code patterns** (Phase 4) - Optional but recommended
8. ✅ **Full integration testing** (Phase 5)
9. ✅ **Update documentation**

## Risk Assessment

| Risk | Impact | Mitigation |
|------|--------|------------|
| Breaking changes in Spring Boot 3 | High | Thorough testing, staged rollout |
| Test failures after upgrade | Medium | Update test configurations, review Testcontainers docs |
| MySQL connector compatibility | Medium | Test with actual database, verify connection pooling |
| Java 25 compatibility issues | Low | Java 25 is backward compatible, but test thoroughly |
| Third-party library incompatibilities | Medium | Check compatibility matrix, update incrementally |

## Success Criteria

- ✅ All code compiles without errors or warnings
- ✅ All existing tests pass
- ✅ Application starts successfully
- ✅ All endpoints respond correctly
- ✅ Database operations work as expected
- ✅ Testcontainers integration tests pass
- ✅ No performance degradation
- ✅ Documentation updated

## Timeline Estimate

- **Phase 1 (Dependencies)**: 2-3 hours
- **Phase 2 (Namespace Migration)**: 1-2 hours
- **Phase 3 (Configuration)**: 1 hour
- **Phase 4 (Code Modernization)**: 3-4 hours (optional)
- **Phase 5 (Testing)**: 2-3 hours
- **Documentation**: 1 hour

**Total Estimated Time**: 10-14 hours

## Next Steps

1. Review and approve this plan
2. Create a feature branch for modernization
3. Execute phases sequentially
4. Conduct thorough testing at each phase
5. Document any issues encountered
6. Merge to main after successful validation

## Additional Resources

- [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [Jakarta EE 9 Migration](https://jakarta.ee/specifications/platform/9/)
- [Java 25 Release Notes](https://openjdk.org/projects/jdk/25/)
- [Testcontainers Documentation](https://www.testcontainers.org/)
- [Hibernate 6 Migration Guide](https://docs.jboss.org/hibernate/orm/6.0/migration-guide/migration-guide.html)