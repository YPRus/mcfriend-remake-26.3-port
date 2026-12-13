# Development

## Source layout

- `src26/` — source compiled for the Minecraft 26.3 Fabric port.
- `assets/` — mod resources, translations, models, and textures.
- `src/` — source for the upstream McFriend Remake 1.5.17 reference; not used by the root build.
- `release/` — packaged beta JAR and checksum.
- `docs/AUTHOR_PERMISSION.md` and `LICENSE` — original permission and licensing documents.

The `forge/`, `neoforge/`, and `mc1165/` directories contain separate legacy projects. They are not part of the root Minecraft 26.3 build.

## Build

Install Git and Java 25 or newer. From the repository root, run:

    .\gradlew.bat --no-daemon compileJava jar

On macOS or Linux:

    ./gradlew --no-daemon compileJava jar

The JAR is created at `build/libs/mcfriend-1.5.17.jar`.

## Contributing

Create a branch from `main` and open a pull request with a concise description of the change. Keep updates focused on the Minecraft 26.3 Fabric port, preserve attribution to DoNila and Serj-Kir, and follow the original LICENSE and author permission terms. Do not commit API keys or other credentials.

## Optional AI dialogue

The mod does not bundle a provider endpoint or API key. Configure `MCFRIEND_LLM_URL` and `MCFRIEND_API_KEY` in the Minecraft process environment, or use JVM properties `mcfriend.llm.url` and `mcfriend.apiKey`. Never include a real key in source files, logs, or issue reports.
