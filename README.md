[![Gradle](https://github.com/mvysny/karibu-testing-groovy/actions/workflows/gradle.yml/badge.svg)](https://github.com/mvysny/karibu-testing-groovy/actions/workflows/gradle.yml)

# Karibu-Testing for Groovy

> [!WARNING]
> **This project is unmaintained.** If you would like to maintain it, please
> [open an issue](https://github.com/mvysny/karibu-testing-groovy/issues) and let's talk.

Groovy extension methods and the `LocatorG` lookup API for
[Karibu-Testing](https://github.com/mvysny/karibu-testing), the browserless unit-testing library
for Vaadin. With them, Groovy tests read like the Kotlin ones:
`_get(Button) { text = "Click me" }._click()`.

This code used to ship with Karibu-Testing as `karibu-testing-v10-groovy` and
`karibu-testing-v10-pro-groovy`, last released in Karibu-Testing 2.7.3. It moved out because no
user is known and Karibu-Testing's maintainer doesn't use Groovy. The two modules are one here.

## Using it

This project publishes nothing to Maven Central. Either:

- **Stay on the last released artifacts**, `com.github.mvysny.kaributesting:karibu-testing-v10-groovy:2.7.3`
  (plus `karibu-testing-v10-pro-groovy:2.7.3` for `ConfirmDialog`). They hold the same code as
  this repository. You can bump `karibu-testing-v10` on its own, as long as its API stays compatible.
- **Or build this repository** with `./gradlew publishToMavenLocal`, add `mavenLocal()` to your
  repositories, and depend on `com.github.mvysny.kaributesting:karibu-testing-groovy:1.0.0-SNAPSHOT`.

You need JDK 21+, Groovy 4.x and Vaadin 25. Bring your own Vaadin: this library compiles against
`vaadin-core` but doesn't pull it in.

## Notes for a new maintainer

- **Coordinates.** Maven Central only lets you publish under a namespace you own, so change
  `group` in `build.gradle.kts` before the first release. `./gradlew clean build publish
  closeAndReleaseStagingRepositories` publishes, given Sonatype credentials and a signing key.
- **Groovy 4.x.** Groovy is an `api` dependency, so moving to Groovy 5 or 6 forces that version on
  every consumer, and on their Spock, which is built per Groovy version.
- **Karibu-Testing version.** This builds against the released `karibu-testing-v10` named in
  `gradle/libs.versions.toml`. A breaking change in Karibu-Testing only shows up here when that
  version is bumped.

## License

Apache 2.0, see [LICENSE](LICENSE).
