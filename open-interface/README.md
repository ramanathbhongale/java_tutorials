# Open Interface

`Payment` is open: any class can implement it. `Wallet` was added by another
team. The project still compiles, then fails when `fee(wallet)` runs.

```bat
run.cmd
```

Expected: `Card` and `Upi` print a fee, then:

```
Exception in thread "main" java.lang.IllegalStateException: Unknown payment type: Wallet
```

The compiler never warned. This is the failure that sealed interfaces move to
build time.
