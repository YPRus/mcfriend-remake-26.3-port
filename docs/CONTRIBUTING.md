# Contributing

Contributions to the Minecraft 26.3 Fabric port are welcome. Open an issue to discuss a bug or proposed change, then submit a focused pull request against `main`.

Build the mod from the repository root with Java 25 or newer:

    .\gradlew.bat --no-daemon compileJava jar

On macOS or Linux:

    ./gradlew --no-daemon compileJava jar

The active source set is `src26/`; mod resources are in `assets/`. Keep the original DoNila and Serj-Kir attribution, follow the [LICENSE](../LICENSE) and [author permission terms](AUTHOR_PERMISSION.md), and do not commit credentials or private player data.
