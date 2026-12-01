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

## Getting it

This project publishes nothing to Maven Central. Either:

- **Stay on the last released artifacts**, `com.github.mvysny.kaributesting:karibu-testing-v10-groovy:2.7.3`
  (plus `karibu-testing-v10-pro-groovy:2.7.3` for `ConfirmDialog`). They hold the same code as
  this repository. You can bump `karibu-testing-v10` on its own, as long as its API stays compatible.
- **Or build this repository** with `./gradlew publishToMavenLocal`, add `mavenLocal()` to your
  repositories, and depend on `com.github.mvysny.kaributesting:karibu-testing-groovy:1.0.0-SNAPSHOT`.

You need JDK 21+, Groovy 4.x and Vaadin 25. Bring your own Vaadin: this library compiles against
`vaadin-core` but doesn't pull it in.

## Usage

[Karibu-Testing's documentation](https://github.com/mvysny/karibu-testing/tree/master/karibu-testing-v10)
explains the concepts; this is how they look in Groovy. Static-import `LocatorG` for the lookup
functions. The extension methods (`_click()`, `_value`, `_upload()`, ...) need no import: Groovy
picks them up from this library's
[extension module descriptor](src/main/resources/META-INF/services/org.codehaus.groovy.runtime.ExtensionModule),
which lists every class that contributes them.

```groovy
import static com.github.mvysny.kaributesting.v10.groovy.LocatorG.*

@CompileStatic
class MainViewTest {
    private static Routes routes

    @BeforeAll
    static void createRoutes() {
        // discover the routes only once, to speed up the tests
        routes = new Routes().autoDiscoverViews("com.vaadin.flow.demo")
    }

    @BeforeEach
    void setupVaadin() {
        MockVaadin.setup(routes)
    }

    @AfterEach
    void tearDownVaadin() {
        MockVaadin.tearDown()
    }

    @Test
    void testGreeting() {
        // simulate a button click as if clicked by the user
        _get(Button) { text = "Click me" }._click()

        // look up the Example Template and assert on its value
        assertEquals("Clicked!", _get(ExampleTemplate)._value)
    }

    @Test
    void testNavigation() {
        RouterUtilsKt.navigateTo("categories")
        Grid<Person> grid = _get(Grid)
        grid.expectRows(1)
    }
}
```

### Looking up components

The lookups only consider **visible** components:

```groovy
_get(Button) { text = "Click me" }          // exactly one; fails on none or several
_find(VerticalLayout) { id = "form" }       // a list, possibly empty
_expectNone(Button) { text = "Delete" }
_expectOne(Button) { text = "Delete" }
```

Each also exists on any component, to search only within it:

```groovy
def form = new AddNewPersonForm()
form._get(TextField) { label = "Name:" }._value = "John Doe"
form._get(Button) { text = "Create" }._click()

_get(FlexLayout) { id = "form" }._get(TextField) { label = "Age" }._value = "45"
```

### Components

```groovy
textField._value = "42"                     // fails if the field is disabled, read-only or invisible
textField._fireValueChange()
div._fireDomEvent("click")
println(UI.current.toPrettyTree())

grid._get(0)                                // the first item
grid._size()
grid.expectRows(25)

upload._upload("hello.txt", "Hello world!".bytes)

_get(LoginOverlay)._login("nbu", "nbusr123")
_get(LoginOverlay)._forgotPassword()

contextMenu._clickItemWithCaption("Save")
gridContextMenu._clickItemWithCaption("Delete", person)
menuBar._clickItemWithCaption("Save")
customersLink._click()                      // a RouterLink

_get(ConfirmDialog)._fireConfirm()
_get(ConfirmDialog)._fireCancel()
_get(ConfirmDialog)._fireReject()

assertEquals("bar", VaadinResponse.current.mock.getCookie("foo").value)
```

### Everything else

A Karibu-Testing function without a Groovy extension method is a static method of its Kotlin
class, called the same way as from Java: `NotificationsKt.expectNotifications("Error")`,
`ShortcutsKt.fireShortcut(Key.SPACE, KeyModifier.CONTROL)`, `LocatorKt._expectInternalServerError()`,
`DialogUtilsKt.getAllDialogs()`, `PrettyPrintTreeKt.setPrettyStringHook(...)`. Karibu-Testing's
documentation shows the Java form of each.

Grid Pro's `_proedit` has no Groovy support. To add your own `SearchSpec` criterion, add a setter
to `SearchSpec` through a
[Groovy extension module](https://mrhaki.blogspot.com/2013/01/groovy-goodness-adding-extra-methods.html).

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
