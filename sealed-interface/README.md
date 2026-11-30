# Sealed Interface

`Payment` is sealed and permits only `Card` and `Upi`. The switch in
`Checkout.fee()` has no `default`: the compiler knows every variant.

```bat
run.cmd
```

Expected:

```
Card    fee = 0.02
Upi     fee = 0.00
```

Now try to add the variant from `broken/Wallet.java`:

```bat
show-compile-error.cmd
```

Expected: the compiler rejects `Wallet` because it is not in the `permits`
list. Nothing ships, nothing crashes.

Fix: add `Wallet` to the `permits` clause and add a case to the switch.

`broken/Wallet.java` stays outside `src` so the normal build still passes.
