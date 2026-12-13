# Multiplayer servers

This beta supports multiplayer, but multiplayer testing is limited and the feature remains experimental.

1. Run a Minecraft 26.3 server with Fabric Loader 0.20.1 or newer and Fabric API 0.169.0+26.3 or newer.
2. Install the McFriend 26.3 Fabric JAR in the server's `mods` folder. Players joining the server should use the same Minecraft, Fabric, and mod versions.
3. Back up the world before testing and report reproducible problems in [Issues](https://github.com/YPRus/mcfriend-remake-26.3-port/issues).

Borya's camera only works while the client tracks him within the server's normal entity-tracking distance. The mod does not force-load remote chunks for camera sessions.
