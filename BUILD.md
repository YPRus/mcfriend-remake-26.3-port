# Building the Minecraft 26.3 Fabric port

See DEVELOPMENT.md for the repository layout, Java/Gradle requirements, compile/package commands, release checksum procedure, and remote workflow.

Windows:

    .\gradlew.bat --no-daemon compileJava jar

macOS/Linux:

    ./gradlew --no-daemon compileJava jar

The output is build/libs/mcfriend-1.5.17.jar. This compile/package command does not run GameTest.