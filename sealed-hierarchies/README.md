# Sealed Hierarchies

`Payment` is sealed and permits `Card` and `Upi`. `Card` is sealed too, and
permits `Visa` and `Mastercard`. `Upi` is final.

The switch in `Checkout.fee()` covers `Visa`, `Mastercard`, and `Upi`. It has
no `default`. The compiler accepts it because exhaustiveness follows the whole
sealed tree, not only the direct `permits` list.

```bat
run.cmd
```

Expected:

```text
Visa        fee = 0.02
Mastercard  fee = 0.02
Upi         fee = 0.00
```

Now add `Amex` to `Card`'s permits list:

```bat
show-compile-error.cmd
```

Expected: `the switch expression does not cover all possible input values`.
The switch was not edited. A change one level down still breaks the top-level
check.

Two ways to fix it:

1. Add `case Amex amex` to the switch.
2. Replace the leaf cases with `case Card card`, which covers every card type,
   including future ones.

## non-sealed

Change `Card` to `non-sealed` and drop its `permits` clause:

```java
public non-sealed interface Card extends Payment {
}
```

Now the compiler cannot list card types. The switch over `Payment` with `Visa`
and `Mastercard` cases fails. It compiles again with either `case Card card`
or a `default` branch. The compiler stops enumerating below the `non-sealed`
line.

Three modifiers, three meanings:

- `final`: no subtypes.
- `sealed`: known subtypes, checked.
- `non-sealed`: unknown subtypes, unchecked.
