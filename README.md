# KITSUNE — After the Rain

> Beneath the moonlight, between falling petals and the silence of a rain-soaked shrine.

A Java-based animated digital artwork inspired by Japanese folklore. A kitsune stands in a nocturnal landscape surrounded by a moonlit shrine, mist, wet ground and drifting leaves and petals. The scene is reinterpreted through three distinct character-based and particle-based rendering techniques.

![Kitsune ASCII preview](preview-0.png)

## Visual styles

| ASCII | Pointillism | Sand grains |
| :---: | :---: | :---: |
| ![ASCII](preview-0.png) | ![Pointillism](preview-1.png) | ![Sand grains](preview-2.png) |

- **ASCII:** monospaced glyphs driven by luminance and color.
- **Pointillism:** colored dots with variable size.
- **Sand grains:** deterministic clusters of fine particles.

Styles are selected manually and do not alternate automatically.

## Features

- Square 1:1 composition, without artificial side borders.
- 1080 × 1080 rendering resolution.
- 360 frames at a target rate of 30 FPS, forming a 12-second repeating sequence.
- Full-color and monochrome modes.
- Java Swing and Java2D desktop interface.
- PNG screenshots and asynchronous PNG, GIF and MP4 export.
- Self-contained executable JAR with compressed animation data.

## Requirements

- Java 17 or newer.
- A graphical desktop environment.
- FFmpeg available on `PATH` for GIF and MP4 export only.
- PowerShell for the included Windows build script.

## Run

Open a terminal in the project root:

```powershell
java -jar .\KITSUNE.jar
```

On Windows, double-click `ABRIR_SEM_TERMINAL.vbs` to launch without a console window.

### Build from source

```powershell
.\compilar.ps1
java -jar .\KITSUNE.jar
```

The build script packages the Java classes and compressed frame data into the executable JAR. Keep the `assets` directory when rebuilding.

## Controls

| Key | Action |
| --- | --- |
| `1` | ASCII |
| `2` | Pointillism |
| `3` | Sand grains |
| `C` | Toggle color / monochrome |
| `Space` | Pause / resume |
| `R` | Restart |
| `S` | Save current PNG screenshot |
| `E` | Export active style as PNG, GIF and MP4 |
| `Esc` | Exit |

## Export

Press `E` during playback or use the command line:

```powershell
java -jar .\KITSUNE.jar --export 0
java -jar .\KITSUNE.jar --export 1
java -jar .\KITSUNE.jar --export 2
```

The style indices are ASCII (`0`), pointillism (`1`) and sand grains (`2`). Exported files are saved in `export/`; screenshots are saved in `captures/`. MP4 output is silent at 1080 × 1080 and 30 FPS; GIF output is 540 × 540 at 15 FPS.

## Project structure

```text
KITSUNE/
├── assets/
│   └── frames.gz
├── src/
│   └── Kitsune.java
├── KITSUNE.jar
├── ABRIR_SEM_TERMINAL.vbs
├── compilar.ps1
├── preview-0.png
├── preview-1.png
├── preview-2.png
├── README.md
└── .gitignore
```

## Rendering architecture

The original animation is converted into compressed RGB matrices with 216 columns and 120 rows. Java reconstructs each visible frame using glyphs, dots or grains, applying luminance-based color enhancement. The source video is not displayed behind the rendered artwork and is not required at runtime.

The square composition is obtained by cropping the original portrait footage rather than stretching it or adding side padding. Some lower scene details are outside the new framing. Motion is derived from the supplied animation rather than a procedural character rig. Playback speed depends on rendering performance, and the loop boundary may be visible.

Compilation and individual style previews were tested in the previous build; complete GUI playback and full video export have not been verified.

---

*An exploration of folklore, atmosphere and motion through code.*
