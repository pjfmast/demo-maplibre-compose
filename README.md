This is a Kotlin Multiplatform project targeting Android, Desktop (JVM), iOS, Web, built with
the [Kotlin Toolchain](https://kotlin-toolchain.org/dev/).

- [/androidApp](./androidApp) contains the Android application.
- [/desktopApp](./desktopApp) contains the desktop (JVM) application.
- [/iosApp](./iosApp) contains the iOS application.
- [/shared](./shared) holds the code shared across your applications — Compose UI, business logic, and platform-specific
  implementations. [src](./shared/src) is for common code; the sibling `src@<platform>` folders (for example
  `src@android`) hold code compiled only for the platform named in the folder.
- [/webApp](./webApp) contains the web application, compiled to WebAssembly with Kotlin/Wasm.

The `kotlin` (macOS/Linux) and `kotlin.bat` (Windows) scripts in the project root are self-bootstrapping wrappers for
the Kotlin Toolchain: they download the pinned toolchain version on first use, so no separate installation is required.
Build the whole project with `./kotlin build` (or `.\kotlin.bat build` on Windows).

MapLibre Compose 0.22.0 requires Kotlin 2.5.0, Java 25 or newer for desktop, and Android compile SDK 37.2 or newer. These
versions are configured in the project.

### Running

Use the run configurations provided by the run widget in your IDE's toolbar. You can also run each module from the
command line:

- Android app: `./kotlin run -m androidApp`
- Desktop app: `./kotlin run -m desktopApp`
- iOS app: `./kotlin run -m iosApp`
- Web app: `./kotlin run -m webApp`

MapLibre Compose needs a native runtime for each desktop platform. The desktop module currently selects the Windows x64
runtime artifact; select the matching runtime artifact in `desktopApp/module.yaml` when building for Linux or macOS. The
new MapLibre Compose 0.22.0 runtime uses the `mln-rs` engine and fixes the Windows Intel Vulkan texture-alignment issue
that affected 0.21.0. On Windows, start the desktop app with native access enabled:

`.\kotlin.bat run -m desktopApp --jvm-args=--enable-native-access=ALL-UNNAMED`

#### Web app

MapLibre Compose 0.22.0 uses the `mln-rs` renderer for WebAssembly. The app no longer needs the MapLibre GL JS bundle,
manual JavaScript dependency copies, an import map, or an `installMaplibreCompose()` call. Build and run it with the
standard Kotlin Toolchain commands above.

### Testing

Run the project's tests with `./kotlin test`, or `./kotlin test -m <module>` for a single module.

### Locatie

Tik op de locatieknop rechtsonder op de kaart om toestemming te vragen en je huidige positie te tonen. De knop laat de
kaart je positie volgen; je kunt dat volgen stoppen door opnieuw op de knop te tikken of de kaart zelf te bewegen. Op
Android zijn coarse- en fine-locationpermissies gedeclareerd en iOS toont een gebruiksbeschrijving in het
locatiedialoogvenster. Browsers geven alleen locatie door via HTTPS of `localhost`. Op desktop hangt locatieondersteuning
af van de platformruntime en beschikbare systeemdiensten.

### Kaartdemo's

Gebruik de keuzeknoppen bovenaan de kaart om te wisselen tussen de Avans-campusdemo en de demo met ProRail/PDOK-
treinstations. De stationdemo haalt GeoJSON op van de PDOK OGC API, groepeert nabijgelegen stations en toont het aantal
per cluster; klik op een cluster om in te zoomen. ProRail-stations hebben een blauw treinicoon, andere beheerders een
grijs icoon; een bruine rand geeft aan dat een cluster ook stations van een andere beheerder bevat. Klik op een los
station om de naam, afkorting, beheerder en beschikbare route- en regiogegevens te zien; tik op de kaart of op Sluiten
om het label te verbergen.
Hiervoor is een internetverbinding nodig.

---

Learn more
about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html), [Kotlin Toolchain](https://kotlin-toolchain.org/dev/), [Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/), [Kotlin/Wasm](https://kotl.in/wasm/).