# Development and release workflow

## Repository map

- src26/ — active Minecraft 26.3 Fabric Java source set. Root Gradle compiles this directory.
- src/ — upstream McFriend 1.5.17 source retained for reference; it is not part of the 26.3 build.
- assets/ — runtime resources, dialogue, translations, models, and textures.
- gradle/ — pinned Gradle wrapper used by the root build.
- docs/AUTHOR_PERMISSION.md and LICENSE — preserved upstream permission and license documents.
- release/v1.5.17-26.3-beta.1/ — prepared beta JAR and checksum.
- README.md and README.ru.md — English and Russian user documentation.
- PORTING_HISTORY.md and release-notes-v1.5.17-26.3-beta.1.md — port lineage and bilingual release notes.

Forge, NeoForge, and 1.16.5 source directories are inherited upstream projects. The root build does not compile them. Cached game/dependency JARs and old release binaries are excluded from the branch tip.

## Remotes and branch

- origin is the YPRus/mcfriend-remake-26.3 fork.
- upstream is Serj-Kir/mcfriend-remake.
- port/26.3 is based on upstream tag v1.5.17. Do not base this port on newer upstream commits unless that is an explicit project decision.

For a fresh clone:

    git remote add origin https://github.com/YPRus/mcfriend-remake-26.3.git
    git remote add upstream https://github.com/Serj-Kir/mcfriend-remake.git
    git fetch upstream refs/tags/v1.5.17:refs/tags/upstream/v1.5.17
    git switch -c port/26.3 refs/tags/upstream/v1.5.17

Use explicit ref names when fetching and pushing. Push only port/26.3 and its release tag after publication approval; do not use git push --all.

## Build

Requirements: Git, Java 25, and network access for the Gradle wrapper and Minecraft/Fabric dependencies. The build uses fabric.loom.disableObfuscation=true for Minecraft 26.3.

    .\gradlew.bat --no-daemon compileJava jar

macOS/Linux:

    ./gradlew --no-daemon compileJava jar

The JAR is written to build/libs/mcfriend-1.5.17.jar. To run the full Gradle lifecycle instead, use the wrapper's build task. The client GameTest is a separate task and is not required for compileJava or jar.

## Package a beta

After compiling and reviewing the release notes, create or update the versioned release directory:

    $releaseDir = 'release/v1.5.17-26.3-beta.1'
    New-Item -ItemType Directory -Force $releaseDir | Out-Null
    Copy-Item build/libs/mcfriend-1.5.17.jar "$releaseDir/mcfriend-1.5.17-26.3-fabric.jar" -Force
    $jar = "$releaseDir/mcfriend-1.5.17-26.3-fabric.jar"
    $hash = (Get-FileHash $jar -Algorithm SHA256).Hash.ToLowerInvariant()
    "$hash  mcfriend-1.5.17-26.3-fabric.jar" | Set-Content "$releaseDir/SHA256SUMS.txt" -Encoding ascii

Commit source and package changes before creating the annotated tag:

    git add src26 assets README.md README.ru.md DEVELOPMENT.md BUILD.md release
    git commit -m "Package Borya Minecraft 26.3 beta"
    git tag -a v1.5.17-26.3-beta.1 -m "Borya — Minecraft 26.3 Fabric Beta 1"

## Credentials

No provider endpoint or API key is embedded in the port sources. Configure MCFRIEND_LLM_URL and MCFRIEND_API_KEY in the Minecraft process environment, or use JVM properties mcfriend.llm.url and mcfriend.apiKey. Never commit credentials or include them in logs or reports.