# UML

```mermaid
classDiagram
    class Pinning {
        <<utility>>
        +monitor() long
        +reentrant() long
    }

    class FanOut {
        <<utility>>
        +unbounded() Result
        +bounded() Result
    }

    class Result {
        <<record>>
        +int calls
        +int peak
        +long elapsedMs
    }

    class Check {
        <<utility>>
        +main(String[] args) void
    }

    Check ..> Pinning : measures
    Check ..> FanOut : measures
    FanOut ..> Result : returns
    Pinning ..> ReentrantLock : uses
```
