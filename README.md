# 🍎 BBM104 Assignment 3 – Platform Game

A 2D side-scrolling platformer built with **Java** and **JavaFX**. Move through a tiled world, collect apples, avoid randomly spawning spikes, and earn points to destroy spikes with a special skill.

🎥 **Demo video:** [Watch on YouTube](https://youtu.be/VvU6FyIeuZU)

---

## 🎮 Gameplay

- The world is **960×480 px**, but the window shows a **480×480 px** viewport that follows the player horizontally.
- Every **3 seconds**, new objects spawn: **2 apples** at random free positions and **1 spike** on top of a random terrain tile or block.
- Collect apples to score. **Every 2 apples = +1 score**, and each time this happens one random spike is removed from the map.
- Touching a spike **resets the game** (map reloaded from `level.txt`, score and counters set to zero).
- With **5 or more score**, press `SPACE` to use the **Spike Destroyer** skill: the spike closest to the player is destroyed and 5 points are deducted (one use per key press).

The HUD at the bottom of the screen shows **Score**, **Apples** and **Spikes**.

## 🕹️ Controls

| Key | Action |
|-----|--------|
| `A` / `←` | Move left |
| `D` / `→` | Move right |
| `W` / `↑` | Jump (only when on the ground) |
| `SPACE` | Spike Destroyer (requires score ≥ 5) |

## 📁 Project Structure

```
.
├── GameEngine.java   # Main class: game loop, input, physics, collisions, spawning, camera, HUD
├── GameObject.java   # Abstract base class (extends StackPane) with sprite-sheet animation
├── Player.java       # Player character (22x26, 11 frames)
├── Apple.java        # Collectible (16x18, 17 frames)
├── Spike.java        # Hazard (14x7)
├── Block.java        # Solid block (20x20)
├── Terrain.java      # Solid terrain tile (48x48)
├── level.txt         # Level definition file
└── assets/           # Sprite images (Player, Apple, Spike, Block, Terrain, Background)
```

### Class overview

`GameObject` loads a sprite sheet and crops it with a viewport. Its `animate(totalFrames, speed)` method advances the frame, and the sprite size is encoded in the asset file name as `Name(WxHxFrames).png`. `Player`, `Apple`, `Spike`, `Block` and `Terrain` are thin subclasses that pass their own asset path and dimensions to it.

`GameEngine` extends `javafx.application.Application` and contains the whole game logic:

- `reset()` – clears the world and rebuilds it from `level.txt`
- `spawn()` – places apples and spikes in valid positions (inside the world, not overlapping terrain/blocks, with enough head-room above spikes)
- `handlePlayerMovement()` – horizontal movement, gravity, jumping and collision resolution
- `handleCollisionsAndGameplay()` – spike death, apple collection, scoring and timed spawning
- `updateCamera()` – horizontal camera that follows the player and stays within world bounds
- `handleSpikeDestroyerSkill()` – the `SPACE` skill

## 🗺️ Level File Format

`level.txt` contains one object per line in the format:

```
ObjectType,x,y
```

Supported object types are `Terrain`, `Block` and `Player`, for example:

```
Terrain,0.0,432.0
Block,200.0,380.0
Player,100.0,300.0
```

Edit this file to design your own levels.

## ⚙️ Requirements

- **JDK 11 or newer**
- **JavaFX SDK** (download from [openjfx.io](https://openjfx.io/))

## ▶️ How to Run

Run the commands below from the project root (the folder that contains `level.txt` and `assets/`), because the game loads these files using relative paths.

**Compile**

```bash
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls *.java
```

**Run**

```bash
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls GameEngine
```

Replace `/path/to/javafx-sdk/lib` with the `lib` folder of your JavaFX SDK (on Windows, e.g. `C:\javafx-sdk\lib`).

> **Using an IDE (IntelliJ IDEA / Eclipse)?** Add the JavaFX SDK as a library, and add the VM options `--module-path /path/to/javafx-sdk/lib --add-modules javafx.controls`. Set the working directory to the project root.

## 🛠️ Technologies

- Java
- JavaFX (scene graph, `AnimationTimer`, `ImageView` sprite sheets)

## 👤 Author

**Sümeyye Durak** – Hacettepe University, Artificial Intelligence Engineering
