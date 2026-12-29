# AscensionCharters

Route Charters, the Charting Atlas, landmarks and Field Research, for Cobblemon servers on Minecraft 1.21.1 (Fabric). It plugs into [AscensionLib](https://github.com/SnobblemonRegions/AscensionLib), which it needs on the same server. Server-side only.

## Building

The build compiles against AscensionLib from a `maven` folder beside this checkout. Clone both next to each other, then:

```
cd AscensionLib
gradlew publishLibrary        # again after every change to AscensionLib
cd ../AscensionCharters
gradlew build                 # tests and the jar, build/libs/AscensionCharters-<version>.jar
gradlew runServer             # a development server with AscensionLib and this mod
```

`gradle.properties` says which AscensionLib version it uses. JDK 21 is needed.

## Where things are

The islands and landmarks under `src/main/resources/data` are written by the scripts in `tools/` (Python 3 with NumPy). Change the script and run it, never the output. World data keeps the `ascensionlib`
namespace, so existing worlds stay valid. The Atlas's models are part of the item art, which lives in AscensionLib.

- [`docs/CHARTERS-DESIGN.md`](docs/CHARTERS-DESIGN.md): Route Charters and the Atlas
- [`docs/FIELD-RESEARCH-DESIGN.md`](docs/FIELD-RESEARCH-DESIGN.md): Field Research
- [`docs/PROFESSOR-REQUESTS.md`](docs/PROFESSOR-REQUESTS.md): the Request Desk

What players and server owners notice is in AscensionLib's changelog. Player data, the wallet, the rules and the item art belong to AscensionLib; this mod reaches it through `com.ascensionlib.feature` and never
names a class of the other feature mods.

MIT, see [`LICENSE`](LICENSE).
