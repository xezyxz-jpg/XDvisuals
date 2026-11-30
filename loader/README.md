# XDvisuals Loader

Standalone Windows launcher for Minecraft Java with Fabric and XDvisuals.

## Current target
- Minecraft 1.21.4
- Fabric Loader
- Fabric API compatible with Minecraft 1.21.4
- Latest XDvisuals JAR from GitHub Releases

## Account modes
- **Offline** — choose a nickname (3–16 Latin letters, digits or underscore). This mode does not authenticate with Microsoft or Ely.by and works only in single-player or on servers that permit offline accounts.
- **Ely.by** — sign in with an Ely.by account. The password is sent over HTTPS directly to Ely.by for authentication and is not saved by the loader. Optional two-factor code is supported. The access token stays in memory for the current launcher session.
- Ely.by skin/session support is added to the game with Authlib Injector from its official distribution endpoint.

## Mod release requirement
The installer fetches the latest non-sources XDvisuals JAR from GitHub Releases. Publish a release with a JAR asset named like `xdvisuals-1.0.0.jar`. The workflow `.github/workflows/release-mod.yml` builds and attaches that JAR when a tag matching `xdvisuals-v*` is pushed.

## Run from source
```powershell
py -3.11 -m venv .venv
.venv\\Scripts\\activate
pip install -r requirements.txt
python app.py
```

The default game directory is `%APPDATA%\\.xdvisuals`; it can be changed in **Настройки**. Settings are saved between launches. The RAM setting controls the Java `-Xmx` limit (2–16 GB). The loader does not overwrite the regular Minecraft installation.

## Build
GitHub Actions workflow `.github/workflows/loader-build.yml` packages the app as a Windows executable.
