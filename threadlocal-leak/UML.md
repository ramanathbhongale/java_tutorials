# UML

```mermaid
classDiagram
    class TenantContext {
        <<utility>>
        -ThreadLocal~String~ TENANT
        -InheritableThreadLocal~String~ INHERITED
        +run() Report
        +print(Report report) void
    }

    class Report {
        <<record>>
        +String leakySecond
        +String fixedSecond
        +String inherited
    }

    class Check {
        <<utility>>
        +main(String[] args) void
    }

    TenantContext ..> Report : returns
    Check ..> TenantContext : verifies
```
