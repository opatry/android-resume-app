---
paths:
  - "**/*Test.kt"
---

# Unit test conventions

- JUnit 4 (`@Test`, `org.junit.Assert`), the `junit` entry of the version catalog.
- No mocking library: use hand-written fakes.
- JVM unit tests live in `src/test/java`.
- Coverage is checked by Kover (`./gradlew koverVerifyCoverage`, 95% floor): every new branch needs its test.
- Each test is named with a backtick sentence in Given/When/Then form, with `// Given`, `// When`, `// Then` comments:

```kotlin
@Test
fun `given a saved profile, when loading it, then the profile is shown`() {
    // Given
    val repository = FakeProfileRepository(profile)

    // When
    val result = loadProfile(repository)

    // Then
    assertEquals(profile, result)
}
```
