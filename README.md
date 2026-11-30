# Sealed vs Open Interfaces

Two Maven projects with the same payment domain. The only difference is how
`Payment` is declared.

| Project | Declaration | Add a new `Wallet` variant | Switch needs `default` |
|---|---|---|---|
| `open-interface` | `interface Payment` | compiles; crashes at runtime | yes |
| `sealed-interface` | `sealed interface Payment` | rejected by the compiler | no |

## Requirements

- JDK 21 (records + pattern matching in switch)
- Maven optional; the `run.cmd` scripts use `javac` directly

## Run

Open interface:

```bat
cd open-interface
run.cmd
```

`Card` and `Upi` print a fee. `Wallet` throws
`IllegalStateException: Unknown payment type: Wallet`.

Sealed interface:

```bat
cd sealed-interface
run.cmd
```

Both permitted types print a fee. The switch has no `default` branch.

Show the compiler guard:

```bat
cd sealed-interface
show-compile-error.cmd
```

This is expected to fail: `Wallet` is not in the `permits` list.

## Build with Maven

From this directory:

```bat
mvn package
```

`sealed-interface/broken/Wallet.java` is outside `src`, so it does not break
the build.
