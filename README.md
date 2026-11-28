# FireworkPvP (Fabric 1.18.2)

Client-side Firework helper mod for Minecraft 1.18.2 Fabric.

## Features
- Press **K** to open the menu
- Toggle helper ON/OFF
- Delay 0–100 ms
- While enabled + holding right-click with Firework Rocket in main hand → auto uses the item

## How to get the JAR (phone friendly)

### Method 1 – GitHub Actions (recommended)

1. Create a new **public** repository on GitHub
2. Upload **all** files from this folder into the repo (keep the folder structure)
3. Go to the **Actions** tab
4. Click the workflow → **Run workflow** (or just push)
5. When it finishes (green check), click the run → download the **FireworkPvP-1.0.0** artifact
6. Put the `.jar` into your Minecraft 1.18.2 Fabric `mods` folder

### Method 2 – Local build (PC)

```bash
./gradlew build
```

JAR will be in `build/libs/FireworkPvP-1.0.0.jar`

## Requirements
- Minecraft 1.18.2
- Fabric Loader
- Fabric API

## Notes
- Client-side only
- Use only on servers that allow it
