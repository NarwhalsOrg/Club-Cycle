

## Logback vs Log4j2 — Config file cheatsheet

| | Logback | Log4j2 |
|---|---|---|
| **File name** | `logback-spring.xml` | `log4j2-spring.xml` |
| **Appender tag** | `<appender>` | `<Appenders>` / `<Console>` / `<RollingFile>` |
| **Logger tag** | `<logger>` | `<Logger>` |
| **Root tag** | `<root>` | `<Root>` |
| **Async** | `AsyncAppender` wrapper | Native `<AsyncLogger>` / `<AsyncRoot>` |
| **Formats** | XML, Groovy | XML, JSON, YAML, Properties |

---

The next common step from here is **profile-based logging** (different log levels for `dev` vs `prod`). Let me know if you'd like that too.