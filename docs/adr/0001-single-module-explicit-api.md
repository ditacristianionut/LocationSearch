# Single module with explicit API mode

The library stays one Gradle module (`:locationsearch`) layered by package (`domain`, `data`, `ui`). Everything outside the public API is `internal`, and Kotlin `explicitApi()` is on, so a new public symbol must be declared on purpose.

Considered: separate `:domain`, `:data`, `:ui` modules. Rejected because three published artifacts is too heavy for a library this small, and `internal` plus explicit API mode enforces the same boundaries. Splitting later is a breaking change for consumers, which is why it is recorded here.
