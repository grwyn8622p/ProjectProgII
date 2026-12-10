"# ProjectProgII" 
"# ProjectProgII" 

# Top-Down Racing Game

Programming II project: a two-player top-down racing game built with Java and JavaFX.

## Requirements

| Tool | Version |
|---|---|
| JDK (not only a Java runtime) | 11 or newer |
| Apache Maven | Tested with 3.9.16 |

You do not need to download JavaFX yourself. Maven downloads JavaFX 11.0.2 and the test library on the first build, which needs an internet connection. The game itself does not use the internet.

## Run the game

Maven uses the JDK named by `JAVA_HOME`. Set it to your own JDK folder: the folder whose `bin` folder contains `javac`.

### Windows (PowerShell)

Run these in the project folder. Change the path to match your computer.

```powershell
$env:JAVA_HOME = "C:\Program Files\OpenLogic\jre-11.0.25.9-hotspot"
mvn -version
mvn clean javafx:run
```

`mvn -version` must report Java 11 or newer. The `JAVA_HOME` setting above lasts only until that terminal is closed. To keep it, add `JAVA_HOME` under "Edit environment variables for your account" in Windows, then open a new terminal.

### macOS or Linux

```bash
export JAVA_HOME=/path/to/your/jdk
mvn clean javafx:run
```

### IntelliJ IDEA

1. Choose **File > Open** and select the project folder.
2. Set the project SDK to JDK 11 or newer under **File > Project Structure**.
3. In the Maven panel, run **Plugins > javafx > javafx:run**.

Use the Maven goal instead of the green button next to `main`, which can fail with "JavaFX runtime components are missing".

## Run the tests

With `JAVA_HOME` set as above:

```
mvn clean test
```

## Vehicle values

Speeds are in screen units per second on a 1280 x 720 world.

| Vehicle | Max speed | Acceleration (per second) | Handling | Collision radius | Speed kept after an obstacle |
|---|---|---|---|---|---|
| Sports Car | 300 | 180 | 150 | 16 | 45%, and handling drops to 35% for 0.8 s |
| Bike | 260 | 140 | 200 | 11 | 30% |
| Truck | 220 | 100 | 110 | 20 | 85% |

- **90-degree turn:** speed kept = `1 - 0.4 x (1 - handling / 220)`.
- **Boost:** for 2 seconds the speed limit is 140% of maximum, with an immediate gain of 25% of maximum speed. Boosts do not stack.
- **Grass:** speed is gradually limited to 40% of maximum.
- **Screen edge:** the vehicle is stopped at the edge and keeps 20% of its speed.

## Race rules

- There are 5 checkpoints. Only the next one in order counts, and only in the forward direction.
- The finish line counts only after all 5 checkpoints.
- Obstacles stay on the track. An object affects a vehicle once per contact.
- If both players cross the final line in one frame, the earlier crossing wins. Identical times are a dead heat.

## Common problems

| Message | Cause and fix |
|---|---|
| `invalid target release: 11` or `release version 11 not supported` | Maven is using an old Java. Set `JAVA_HOME` as shown above. |
| `JavaFX runtime components are missing` | The game was started directly. Use `mvn javafx:run`. |
| `mvn` is not recognized | Maven is not installed, or its `bin` folder is not on `PATH`. |

## Project layout

```
pom.xml                      Build settings and dependencies
src/main/java/com/racegame/  Java source code
src/main/resources/styles/   JavaFX stylesheets
  Main.java                  Starts the game
  vehicle/                   Vehicles, their types, driving input and positions (no JavaFX)
  track/                     Player, track, track objects and race rules (no JavaFX)
  ui/                        Screens, drawing, keyboard input and the game loop
src/test/java/               Automated tests
```
