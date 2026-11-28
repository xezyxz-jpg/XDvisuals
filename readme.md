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

This is a conservative rebrand of the existing Haron source tree. The original Java package names, entrypoint class (`ru.haron.Haron`), Mixin package/configuration, and `assets/haron` resource namespace are intentionally retained so existing imports, mixins, identifiers, textures, sounds, shaders, and configuration behavior are not broken by a cosmetic rename.

Fabric mod id: `xdvisuals`  
Display name: `XDvisuals`  
Minecraft: `1.21.4`  
Loader: Fabric  
Java: `21`
