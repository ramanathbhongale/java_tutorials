# Why sealed interfaces exist

One domain, two versions. The first compiles and fails at runtime. The second
fails at compile time, on purpose.

| Version | Declaration | Add Fax | Switch |
|---|---|---|---|
| `demo.before` | `interface Contact` | compiles; throws at runtime | needs a fallback |
| `demo.after` | `sealed interface Contact permits ...` | rejected by the compiler | exhaustive, no default |

## Run

```bat
run.cmd
```

Expected output:

```text
BEFORE: plain interface, open set
  Email         -> inbox:raman@example.com
  Phone         -> call:+91 98765 43210
  PostalAddress -> letter:Pune
  Fax           -> java.lang.IllegalArgumentException: Unknown contact type: Fax
  (the build passed; the failure waited for a real Fax)

AFTER: sealed interface, closed set
  Email         -> inbox:raman@example.com
  Phone         -> call:+91 98765 43210
  PostalAddress -> letter:Pune
  a fourth type is rejected by the compiler

CHECK OK: before is open, after is sealed with 3 permits, every route is covered
```

## Show the compiler guard

```bat
show-compile-error.cmd
```

Attempt 1 adds `Fax` outside the permits clause. Attempt 2 adds `Wallet` to the
permits clause and forgets it in a switch. Both builds fail.

## The point

An open interface is an open set. A switch over an open set can never be
proven complete. A sealed interface makes the set finite, so the compiler can
prove that every case is handled. That is the property the OpenAPI generator
uses later: a closed set can be enumerated.
