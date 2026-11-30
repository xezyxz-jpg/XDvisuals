# XDvisuals Loader

Standalone Windows launcher for Minecraft Java with Fabric and XDvisuals.

## Current target
- Minecraft 1.21.4
- Fabric Loader (latest stable supported by minecraft-launcher-lib)
- XDvisuals mod downloaded from the latest GitHub Release of `xezyxz-jpg/XDvisuals`

## Microsoft account setup
The launcher uses the official Microsoft/Minecraft account flow through `minecraft-launcher-lib`. Set `XDVISUALS_AZURE_CLIENT_ID` to the Client ID of a Microsoft Entra public-client application configured for desktop/mobile authentication. The launcher never accepts or stores Microsoft passwords. If this variable is missing, sign-in explains the setup requirement instead of using fake/offline credentials.

## Run from source
```powershell
py -3.11 -m venv .venv
.venv\\Scripts\\activate
pip install -r requirements.txt
python app.py
```

The game directory is `%APPDATA%\\.xdvisuals` so the loader keeps its own instance and does not overwrite the user's regular Minecraft installation.

## Build
GitHub Actions workflow `loader-build.yml` packages the app as a Windows executable.
