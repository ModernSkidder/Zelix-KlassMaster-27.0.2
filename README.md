# Zelix KlassMaster 27.0.2 — Source Code

Zelix KlassMaster 27.0.2 decompiled source code

## Requirements

- JDK 8 or newer (the build targets `--release 8`; JDK 21 is what it is developed against)
- Internet access on the first `gradlew` run, so the Gradle 8.14.5 distribution can be downloaded

## Layout

```
build.gradle              Gradle build script (java + application plugin)
settings.gradle           rootProject.name = 'zkm27'
gradlew / gradlew.bat     Gradle wrapper
lib/                      build-time dependencies (ant, wtk stubs)
src/main/java/            ~1550 .java sources
src/main/resources/       images, html help pages, zkm-templates/*.class
```

## Tasks

| Task | What it does |
| --- | --- |
| `gradlew run` | Builds `build/libs/ZKM-27.0.2.jar` and launches the GUI from that jar |
| `gradlew runJar` | Same as `run`, but skips the up-to-date check — handy while iterating on the UI |
| `gradlew jar` | Produces the runnable jar only |
| `gradlew build` | Compile + jar + assemble |

### Windows

```bat
gradlew.bat run
```

### Linux / macOS

```bash
./gradlew run
```

The working directory of `run` is the project root, so `ZKM_log.txt`, `ZKM_O.ser`
and friends are written there (they are git-ignored).

## Running the jar directly

```bash
java -jar build/libs/ZKM-27.0.2.jar
```

## Notes

- `com.zelix.ZKM` is the entry point; it reflectively instantiates
  `com.zelix.klassmaster.KlassMaster`, which is where the GUI is started.
- On startup the evaluation build shows the `Zelix KlassMaster Evaluation`
  license dialog (`com.zelix.klassmaster.ui.dialog.EvaluationLicenseDialog`).
  Choosing *I agree* opens the main window and the `Initial Helper Dialog`;
  *I don't agree* exits.
- License text shown in the splash/About banner comes from
  `com.zelix.klassmaster.license.LicenseDetails`.
- Command-line / script mode does not open any window and is unaffected by the dialog.

## Special Thanks / 特别鸣谢

- **[cubk](https://github.com/StylesFoundation/OpenZKM)** — [OpenZKM](https://github.com/StylesFoundation/OpenZKM)
  was used as the naming reference when restoring the obfuscated class, field, method and local
  variable names in this source tree.

  本项目在还原被混淆的类名、字段名、方法名与局部变量名时，参考了
  [OpenZKM](https://github.com/StylesFoundation/OpenZKM) 的官方命名。
