----
name: java-migration
description: "Comprehensive best practices for adopting new Java 25 features"
----

# Java 25 Upgrade Guide

## Project Context

This provides instructions for upgrading Java projects to JDK 25, covering language features, API changes, deprecated APIs.

## Language Features and API Changes

### Records

**Migration Pattern**: Convert data classes to records

```java
// Old: Traditional data class
public class Person {
    private final String name;
    private final int age;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
 }

    public String name() { return name; }
    public int age() { return age; }

 @Override
    public boolean equals(Object obj) { /* boilerplate */ }
 @Override
    public int hashCode() { /* boilerplate */ }
 @Override
    public String toString() { /* boilerplate */ }
}

// New: Record (Java 16+)
public record Person(String name, int age) {
    // Compact constructor for validation
    public Person {
        if (age < 0) throw new IllegalArgumentException("Age cannot be negative");
 }

    // Custom methods can be added
    public boolean isAdult() {
        return age >= 18;
 }
}
```

### Text Blocks

**Migration Pattern**: Use text blocks for multi-line strings

```java
// Old: Concatenated strings
String sql = "SELECT hero FROM Hero hero " +
                        "where hero.city LIKE :searchCriteria OR " +
                        "hero.name LIKE :searchCriteria OR " +
                        "hero.universum = :searchCriteria";

// New: Text blocks (Java 15+)
String sql = """
 SELECT p.id, p.name, p.email,
 a.street, a.city, a.state
 FROM person p
 JOIN address a ON p.address_id = a.id
 WHERE p.active = true
 ORDER BY p.name
 """;

// With string interpolation methods
String json = """
 {
 "name": "%s",
 "age": %d,
 "city": "%s"
 }
 """.formatted(name, age, city);
```

### Vars

**Migration Pattern**: Use var for local variable type inference with short-methods or inner-loops

```java
// Old: Class type
Map<String, String> map =
    new HashMap<String, String>();
for (Map.Entry<String, String> entry : map.entrySet()) {

}

// New: Using var
var map =
    new HashMap<String, String>();
for (var entry : map.entrySet()) {

}
```

## Summary

Use this skill to apply changes to Java code.
