# Exception Handling Structure

## Folder Structure

```bash
exception/
├── AppException.java               # Abstract base
├── ResourceNotFoundException.java  # 404
├── BadRequestException.java        # 400
├── ConflictException.java          # 409
├── GlobalExceptionHandler.java     # @RestControllerAdvice
├── ErrorResponse.java              # Response DTO
└── ErrorCode.java                  # Enum (optional)
```

---

## How They Connect at Runtime

```bash
Controller throws ResourceNotFoundException
        ↓
GlobalExceptionHandler catches it (via AppException handler)
        ↓
Reads:
   - getStatus() → 404
   - getErrorCode() → "RESOURCE_NOT_FOUND"
        ↓
Builds ErrorResponse:
   - status
   - errorCode
   - message
   - timestamp
   - request path
        ↓
Returns ResponseEntity<ErrorResponse> as JSON to client
```

---

## Purpose of Each File

| File                             | Annotation / Type                         | Purpose                                             | Key Detail                                                                        |
| -------------------------------- | ----------------------------------------- | --------------------------------------------------- | --------------------------------------------------------------------------------- |
| `AppException.java`              | `abstract class extends RuntimeException` | Base class for all custom exceptions                | Holds `HttpStatus` + `errorCode`, so child exceptions carry their own HTTP status |
| `ResourceNotFoundException.java` | `extends AppException`                    | Thrown when a requested resource does not exist     | Hardcodes `HttpStatus.NOT_FOUND (404)` and `ErrorCode.RESOURCE_NOT_FOUND`         |
| `BadRequestException.java`       | `extends AppException`                    | Thrown when input is invalid (business logic level) | Hardcodes `HttpStatus.BAD_REQUEST (400)`                                          |
| `ConflictException.java`         | `extends AppException`                    | Thrown when request conflicts with existing data    | Hardcodes `HttpStatus.CONFLICT (409)`                                             |
| `GlobalExceptionHandler.java`    | `@RestControllerAdvice`                   | Centralized exception handling                      | Uses `@ExceptionHandler` methods; avoids try/catch in controllers                 |
| `ErrorResponse.java`             | `POJO / DTO`                              | Defines API error response structure                | Fields: `status`, `errorCode`, `message`, `timestamp`, `path`, `errors`           |
| `ErrorCode.java`                 | `enum`                                    | Machine-readable error codes                        | Keeps API contract stable (e.g., `RESOURCE_NOT_FOUND`)                            |

---
