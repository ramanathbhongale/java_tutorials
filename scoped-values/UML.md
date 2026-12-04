# UML

```mermaid
classDiagram
    class RequestScope {
        <<utility>>
        +ScopedValue~String~ TENANT
        +run() Report
        +print(Report report) void
    }

    class Report {
        <<record>>
        +String inside
        +String nested
        +String restored
        +String forked
        +boolean boundAfterRun
        +boolean boundedAfterRun
    }

    class Check {
        <<utility>>
        +main(String[] args) void
    }

    RequestScope ..> Report : returns
    Check ..> RequestScope : verifies
    RequestScope ..> StructuredTaskScope : forks inside the binding
```
