# Logging Implementation Guide

## Overview

The ClubCycle application has comprehensive logging configured with LogBack. This guide explains how to use the logging system to monitor everything and track data flow across all endpoints and connections.

## Log Levels

| Level   | Use For                                          |
| :------ | ------------------------------------------------ |
| `TRACE` | Very detailed diagnostic info                    |
| `DEBUG` | Development debugging, parameters, return values |
| `INFO`  | Normal app events, important business operations |
| `WARN`  | Unexpected but recoverable                       |
| `ERROR` | Failures that need attention                     |

Setting a level means that level **and above** are logged. So `INFO` logs INFO, WARN, and ERROR — but not DEBUG or TRACE.

## Components Implemented

### 1. LogBack Configuration (`src/main/resources/logback.xml`)

- Console logging for immediate feedback
- File-based logging with rolling policies (10MB max per file, 30-day retention)
- Separate log files for:
  - `clubcycle-all.log` - All logs
  - `clubcycle-error.log` - Error logs only
  - `clubcycle-http.log` - HTTP request/response logs

### 2. HTTP Request/Response Logging Filter

**File**: `src/main/java/com/ClubCycle/ClubCycle/filter/HttpLoggingFilter.java`

Automatically logs:

- Incoming request (URI, method, parameters, headers, remote address)
- Outgoing response (status, response time, headers)
- Request/response metadata for monitoring

**Example Output**:

```
========== INCOMING REQUEST ==========
Request URI: /api/users
Request Method: POST
Remote Address: 192.168.1.1
Request Parameters: {name=John, email=john@example.com}
Headers: {content-type=application/json, authorization=Bearer token...}
=====================================

========== OUTGOING RESPONSE ==========
Request URI: /api/users
Request Method: POST
Response Status: 201
Response Time: 145ms
Response Headers: {content-type=application/json}
=======================================
```

### 3. Aspect-Oriented Programming (AOP) Logging

**File**: `src/main/java/com/ClubCycle/ClubCycle/util/LoggingAspect.java`

Automatically intercepts and logs:

- **Controller methods** - Endpoint execution time and return values
- **Service methods** - Business logic execution with parameters and results
- **Repository methods** - Database queries and execution time
- **Exceptions** - All exceptions with stack traces

### 4. Centralized Logging Utility

**File**: `src/main/java/com/ClubCycle/ClubCycle/util/LoggerUtil.java`

Helper methods for consistent logging across the application

### 5. Application Configuration

**File**: `src/main/resources/application.properties`

Configured logging levels for all packages and components

---

## How to Use

### Basic Usage in Your Classes

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YourService {
    private static final Logger logger = LoggerFactory.getLogger(YourService.class);

    public void yourMethod() {
        logger.info("This is an info log");
        logger.debug("This is a debug log");
        logger.warn("This is a warning log");
        logger.error("This is an error log", new Exception());
    }
}
```

### Using LoggerUtil for Advanced Features

```java
import com.ClubCycle.ClubCycle.util.LoggerUtil;

public class YourController {
    private static final Logger logger = LoggerFactory.getLogger(YourController.class);

    @GetMapping("/api/users/{id}")
    public UserDto getUser(@PathVariable Long id) {
        // Generate trace ID for this request
        String traceId = LoggerUtil.generateTraceId();
        LoggerUtil.setUserId(String.valueOf(id));

        try {
            LoggerUtil.logEndpointAccess(logger, "/api/users/" + id, "GET");

            // Your business logic here
            UserDto user = userService.getUserById(id);

            LoggerUtil.logDataFlow(logger, "USER_RETRIEVED", user.toString());
            return user;
        } catch (Exception e) {
            LoggerUtil.logError(logger, "USER_NOT_FOUND", "Failed to retrieve user", e);
            throw e;
        } finally {
            LoggerUtil.clearContext();
        }
    }
}
```

### Data Flow Tracking Example

```java
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    public UserDto createUser(UserDto userDto) {
        long startTime = System.currentTimeMillis();

        logger.debug("Creating user: {}", userDto.getEmail());
        LoggerUtil.logDataFlow(logger, "USER_CREATION_START", userDto.toString());

        try {
            // Validate user
            userRepository.save(userEntity);
            LoggerUtil.logDataFlow(logger, "USER_SAVED_TO_DB", userEntity.getId());

            // Assign roles
            roleService.assignDefaultRoles(userEntity);
            LoggerUtil.logDataFlow(logger, "DEFAULT_ROLES_ASSIGNED", userEntity.getId());

            long duration = System.currentTimeMillis() - startTime;
            LoggerUtil.logPerformance(logger, "CREATE_USER", duration);

            return mapper.toDto(userEntity);
        } catch (Exception e) {
            LoggerUtil.logError(logger, "USER_CREATION_FAILED", userDto.getEmail(), e);
            throw e;
        }
    }
}
```

---

## Configuration

### Log Levels in `application.properties`

```properties
# Root logger level
logging.level.root=INFO

# Application-specific levels
logging.level.com.ClubCycle.ClubCycle=DEBUG
logging.level.com.ClubCycle.ClubCycle.controller=DEBUG
logging.level.com.ClubCycle.ClubCycle.service=DEBUG
logging.level.com.ClubCycle.ClubCycle.repository=DEBUG
logging.level.com.ClubCycle.ClubCycle.filter=DEBUG

# Hibernate query logging
logging.level.org.hibernate.SQL=DEBUG

# Log file configuration
logging.file.name=logs/application.log
logging.file.max-size=10MB
logging.file.max-history=30
```

---

## Log Output Examples

### Method Execution Log (via AOP)

```
>>> CONTROLLER ENDPOINT: UserController.createUser
    Parameters: [UserDto(email=user@example.com)]
✓ ENDPOINT: UserController.createUser completed in 157ms
```

### Service Layer Log

```
>>> SERVICE METHOD START: UserService.getUserById
    Parameters: [123]
✓ SERVICE: UserService.getUserById executed in 45ms | Return: UserDto(...)
<<< SERVICE METHOD END: UserService.getUserById
```

### Database Query Log

```
>>> DATABASE QUERY: UserRepository.findById
    Parameters: [123]
✓ DATABASE: UserRepository.findById executed in 12ms
```

---

## Log File Locations

After running the application, logs will be stored in:

```
logs/
├── clubcycle-all.log              # All logs
├── clubcycle-error.log            # Only errors
├── clubcycle-http.log             # HTTP traffic
├── clubcycle-all-2026-04-15.1.log # Archived daily logs
└── ...
```

---

## Troubleshooting

### Logs Not Appearing?

1. Check `application.properties` logging levels
2. Verify `logback.xml` is in `src/main/resources/`
3. Check that Spring AOP is enabled (aspect methods need `@Component` on aspect class)
4. Rebuild the project: `mvn clean package`

### Logs Too Verbose?

Adjust levels in `application.properties`:

```properties
logging.level.com.ClubCycle.ClubCycle=INFO  # Change from DEBUG to INFO
```

### Logs Too Sparse?

Enable DEBUG logging:

```properties
logging.level.com.ClubCycle.ClubCycle=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

---

## Best Practices

1. **Use Loggers**: Create a logger in each class for context

   ```java
   private static final Logger logger = LoggerFactory.getLogger(YourClass.class);
   ```

2. **Log at Right Levels**:
   - DEBUG for technical details
   - INFO for business events
   - ERROR for failures

3. **Include Context**: Log important IDs and values

   ```java
   logger.info("User {} logged in successfully", userId);
   ```

4. **Catch and Log**: Always log exceptions

   ```java
   catch (Exception e) {
       logger.error("Failed to process request", e);
   }
   ```

5. **Use MDC for Tracing**: Set trace/user IDs for request tracking
   ```java
   LoggerUtil.setTraceId(traceId);
   LoggerUtil.setUserId(userId);
   ```

---

## Docker Logging

When running in Docker, logs are available in containers:

```bash
docker logs clubcycle-production-clubcycle-1
docker logs clubcycle-production-clubcycle-1 --tail 100  # Last 100 lines
```

Place this in `src/main/resources/logback-spring.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>

    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Rolling File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/app.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <!-- Rolls over daily, keeps 30 days -->
            <fileNamePattern>logs/app-%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- Package-level logger -->
    <logger name="com.yourpackage" level="DEBUG" additivity="false">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </logger>

    <!-- Root logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>

</configuration>
```

### Using the logger in your Java class

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public void createUser(String name) {
        log.debug("Creating user: {}", name);   // only logged if level = DEBUG
        log.info("User created: {}", name);
        log.warn("Disk space low");
        log.error("Something failed", new RuntimeException("DB error"));
    }
}
```

## Log4j2

### Dependency

Swap out Logback for Log4j2
In `pom.xml`, you must **exclude** the default Logback and **add** Log4j2.

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
    <exclusions>
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-logging</artifactId>
        </exclusion>
    </exclusions>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-log4j2</artifactId>
</dependency>
```

---

### Basic config via `application.properties`

Same as Logback — Spring Boot abstracts this:

```properties
# Log levels
logging.level.root=INFO
logging.level.com.yourpackage=DEBUG

# Log to a file
logging.file.name=logs/app.log

# Console pattern
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

---

### Full config via `log4j2-spring.xml`

Place this in `src/main/resources/log4j2-spring.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">

    <Appenders>

        <!-- Console Appender -->
        <Console name="CONSOLE" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
        </Console>

        <!-- Rolling File Appender -->
        <RollingFile name="FILE"
                     fileName="logs/app.log"
                     filePattern="logs/app-%d{yyyy-MM-dd}.log">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
            <Policies>
                <!-- Rolls over daily -->
                <TimeBasedTriggeringPolicy interval="1" modulate="true"/>
                <!-- Also rolls when file exceeds 10MB -->
                <SizeBasedTriggeringPolicy size="10MB"/>
            </Policies>
            <!-- Keep max 30 rolled files -->
            <DefaultRolloverStrategy max="30"/>
        </RollingFile>

    </Appenders>

    <Loggers>

        <!-- Package-level logger -->
        <Logger name="com.yourpackage" level="DEBUG" additivity="false">
            <AppenderRef ref="CONSOLE"/>
            <AppenderRef ref="FILE"/>
        </Logger>

        <!-- Root logger -->
        <Root level="INFO">
            <AppenderRef ref="CONSOLE"/>
            <AppenderRef ref="FILE"/>
        </Root>

    </Loggers>

</Configuration>
```

---

### Async Logging (Log4j2's biggest advantage)

Log4j2 has **built-in async loggers** using the LMAX Disruptor — much faster than Logback's `AsyncAppender`.

**Add the LMAX Disruptor dependency:**

```xml
<dependency>
    <groupId>com.lmax</groupId>
    <artifactId>disruptor</artifactId>
    <version>3.4.4</version>
</dependency>
```

**Option A — Make ALL loggers async** (simplest, recommended):

Add this to `log4j2-spring.xml` inside `<Configuration>`:

```xml
<Configuration status="WARN">

    <Appenders>
        <!-- same as above -->
    </Appenders>

    <Loggers>
        <AsyncRoot level="INFO">
            <AppenderRef ref="CONSOLE"/>
            <AppenderRef ref="FILE"/>
        </AsyncRoot>
    </Loggers>

</Configuration>
```

**Option B — Mix sync + async** (fine-grained control):

```xml
<Loggers>
    <!-- This specific logger is async -->
    <AsyncLogger name="com.yourpackage" level="DEBUG" additivity="false">
        <AppenderRef ref="FILE"/>
    </AsyncLogger>

    <!-- Root stays sync -->
    <Root level="INFO">
        <AppenderRef ref="CONSOLE"/>
    </Root>
</Loggers>
```

---

### Using the logger in your Java class

Identical to Logback both use SLF4J.

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    public void placeOrder(String orderId) {
        log.debug("Processing order: {}", orderId);
        log.info("Order placed: {}", orderId);
        log.warn("Inventory running low for order: {}", orderId);
        log.error("Failed to place order: {}", orderId, new RuntimeException("DB timeout"));
    }
}
```

> Because you code against **SLF4J**, your Java classes are **identical** whether you use Logback or Log4j2 underneath. Only the config files differ.

---

## Difference between LogBack and Log4j2

| Topic                      | LogBack                                                                 | Log4j2                                                                          |
| :------------------------- | :---------------------------------------------------------------------- | :------------------------------------------------------------------------------ |
| **Default in Spring Boot** | Yes — included out of the box via `spring-boot-starter`                 | No — must exclude Logback and add `spring-boot-starter-log4j2`                  |
| **SLF4J Support**          | Native (same author as SLF4J)                                           | Supported                                                                       |
| **Configuration File**     | `logback-spring.xml` or `logback.xml` (XML or Groovy)                   | `log4j2-spring.xml` or `log4j2.xml` (XML, JSON, YAML, or Properties)            |
| **Async Logging**          | Via `AsyncAppender` (circular buffer, size 256 by default)              | Via dedicated async loggers using LMAX Disruptor ring buffer                    |
| **Performance**            | ~1.6× faster than Log4j2 in synchronous logging (Logback benchmark)     | Faster than Logback's AsyncAppender under high load                             |
| **Config Hot Reload**      | Supported — reloads without dropping events                             | Supported — reloads without losing any log events during updates                |
| **Filtering**              | More fine-grained than original Log4j; can stop at WARN level           | Advanced filtering with plugin architecture                                     |
| **Spring Profile Support** | `<springProfile>` element in `logback-spring.xml`                       | `Log4j2 Lookups` with `spring.*` prefix                                         |
| **Security (Log4Shell)**   | Not affected                                                            | Critical vulnerability (Log4Shell) found in Dec 2021; patched in v2.17.0+       |
| **Community / Docs**       | Larger pool of resources since it has been around longer                | Strong but newer community                                                      |
| **Best For**               | Most apps — simple setup, good performance, default Spring Boot support | Complex or high-performance needs like async logging or multiple config formats |

---

## Logback vs Log4j2 — Config file cheatsheet

| Topic            | Logback                 | Log4j2                                        |
| :--------------- | :---------------------- | :-------------------------------------------- |
| **File name**    | `logback-spring.xml`    | `log4j2-spring.xml`                           |
| **Appender tag** | `<appender>`            | `<Appenders>` / `<Console>` / `<RollingFile>` |
| **Logger tag**   | `<logger>`              | `<Logger>`                                    |
| **Root tag**     | `<root>`                | `<Root>`                                      |
| **Async**        | `AsyncAppender` wrapper | Native `<AsyncLogger>` / `<AsyncRoot>`        |
| **Formats**      | XML, Groovy             | XML, JSON, YAML, Properties                   |

The next common step from here is **profile-based logging** (different log levels for `dev` vs `prod`). Let me know if you'd like that too.

---

> **Key Takeaway:** Spring Boot uses Logback by default. Both frameworks support Spring profile-aware configuration — Logback via `springProfile` element, Log4j2 via spring-prefixed Lookups.

---

## Sources

- [Engineering Digest YouTube Video on Logging](https://youtu.be/bphMYrTv8pA?si=iGYl8BX99WfdKbEj)
- [Baeldung Website documentation for LogBack](https://www.baeldung.com/logback)
- [Baeldung Website documentation for Log4j2](https://www.baeldung.com/log4j2-appenders-layouts-filters)
- [Baeldung — Spring Boot Logback &amp; Log4j2 Extensions](https://www.baeldung.com/spring-boot-logback-log4j2)
- [Stackify — Java Logging Frameworks Compared](https://stackify.com/compare-java-logging-frameworks/)
