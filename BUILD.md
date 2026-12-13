# Build the Minecraft 26.3 Fabric port

Requirements: Git, Java 25 or newer, and internet access to download Gradle and Minecraft/Fabric dependencies.

Windows:

    .\gradlew.bat --no-daemon compileJava jar

macOS/Linux:

    ./gradlew --no-daemon compileJava jar

The JAR is written to `build/libs/mcfriend-1.5.17.jar`. See [DEVELOPMENT.md](DEVELOPMENT.md) for the source layout and contribution notes.
