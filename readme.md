# XDvisuals

Client-side Minecraft visual mod for **Minecraft 1.21.4** on **Fabric**.

## Build

Requires **JDK 21**.

Windows PowerShell:

```powershell
.\gradlew.bat build
```

Linux / macOS:

```bash
./gradlew build
```

The distributable JAR is created in `build/libs/` and uses the `xdvisuals-1.0.0` artifact name.

## Source compatibility notes

The player-facing mod name, mod id, artifact name, runtime client label, and log messages use **XDvisuals**. Internal Java package/class names and resource namespaces are retained in this compatibility build so existing imports, mixins, textures, sounds, shaders, and configuration references continue to resolve. These internal identifiers are not the name shown in the Minecraft Mods list.

Fabric mod id: `xdvisuals`  
Display name: `XDvisuals`  
Minecraft: `1.21.4`  
Loader: Fabric  
Java: `21`
