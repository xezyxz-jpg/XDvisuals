# XDvisuals Loader

Standalone Windows launcher for Minecraft Java with Fabric and XDvisuals.

## Current target
- Minecraft 1.21.4
- Fabric Loader (latest stable supported by minecraft-launcher-lib)
- Fabric API compatible with Minecraft 1.21.4
- XDvisuals mod downloaded from the latest GitHub Release of `xezyxz-jpg/XDvisuals`

## Microsoft sign-in
The loader uses the official Microsoft/Minecraft account flow through `minecraft-launcher-lib`. On first sign-in, it asks for the Microsoft Entra **Client ID** of a public-client/desktop application. The ID is saved in `%APPDATA%\\.xdvisuals\\settings.json`. The loader does not ask for or store the Microsoft password. The account must own Minecraft: Java Edition.

## Mod release requirement
The installer fetches the latest non-sources XDvisuals JAR from GitHub Releases. Publish a release with a JAR asset named like `xdvisuals-1.0.0.jar`. The workflow `.github/workflows/release-mod.yml` builds and attaches that JAR when a tag matching `xdvisuals-v*` is pushed.

## Run from source
```powershell
py -3.11 -m venv .venv
.venv\\Scripts\\activate
pip install -r requirements.txt
python app.py
```

The game directory is `%APPDATA%\\.xdvisuals`; the loader does not overwrite the regular Minecraft installation.

## Build
GitHub Actions workflow `.github/workflows/loader-build.yml` packages the app as a Windows executable.
