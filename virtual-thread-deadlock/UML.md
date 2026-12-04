# UML

```mermaid
classDiagram
    class Account {
        -int id
        -ReentrantLock lock
        -int balance
        +id() int
        +balance() int
        +lock() ReentrantLock
        +moveTo(Account target, int amount) void
    }

    class Transfer {
        <<utility>>
        +oppositeOrder(Account a, Account b, long holdMs) Result
        +orderedById(Account a, Account b, long holdMs) Result
        +print(Result result) void
    }

    class Result {
        <<record>>
        +String mode
        +long elapsedMs
        +int completed
        +int stuck
        +boolean detectorSawDeadlock
    }

    Transfer ..> Account : locks
    Transfer ..> Result : returns
```
