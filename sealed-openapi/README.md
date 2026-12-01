# Sealed OpenAPI

`Contact` is sealed and permits `Email`, `Phone`, and `PostalAddress`. Each
variant is a record, so the model has no untyped `String` for a contact.

`OpenApi.generate()` walks the `permits` graph with
`Class.getPermittedSubclasses()`. The `oneOf` list in `openapi.yaml` is built
from the same list the compiler checks. There is no second inventory to edit.

```bat
run.cmd
```

Expected:

```text
wrote ...\openapi.yaml
variants: Email, Phone, PostalAddress
contract check passed: 3 variants
email raman@example.com
phone +491701234567
address Berlin, DE
```

Each record component becomes an OpenAPI property. `@ApiPattern` adds a JSON
Schema `pattern` to the field, so the email, phone, and country rules travel
with the domain object.

Now add `WhatsApp` without changing `Contact`:

```bat
show-compile-error.cmd
```

Expected: `class WhatsApp is not allowed to extend sealed class: Contact`.
The model cannot grow silently, and the generated schema cannot list a type
the code rejects.

Add `WhatsApp` to `Contact`'s permits list, add it to `ContactBook`'s switch,
and run again. The generated `oneOf` gains the new schema automatically. The
switch fails until the new case is handled.
