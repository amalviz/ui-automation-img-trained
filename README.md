# Intimgdr Vision Automation Framework — MVP

Automate Intimgdr UI interactions using annotated screenshots. Paint a green circle on a screenshot, describe the action in YAML, and the framework clicks the right spot on screen.

---

## How it works

1. Take a screenshot of the Intimgdr UI at the moment you want to interact with it.
2. Open the screenshot in any image editor (Paint, GIMP, Photoshop, etc.).
3. Draw a **solid green circle** over the UI element you want to interact with.
   - Use pure `#00FF00` or `#00CC00` — avoid dark greens or olive tones.
   - The circle just needs to cover the target; size does not matter as long as it is visible.
4. Save the annotated PNG into your test-case folder.
5. Add an entry to `steps.yaml` referencing the image and the desired action.

The framework detects the green marker's centroid, maps it proportionally to your current screen resolution, and executes the action using the Java AWT Robot.

---

## Project structure

```
intimgdr-vision-mvp/
├── pom.xml
├── src/main/java/com/intimgdr/mvp/
│   ├── vision/GreenMarkerDetector.java   # Detects green marker → screen Point
│   ├── actions/ActionType.java           # Enum: CLICK, DOUBLE_CLICK, RIGHT_CLICK, HOLD, RELEASE
│   ├── actions/MouseDispatcher.java      # Executes actions via java.awt.Robot
│   ├── config/StepConfig.java            # POJO for one step
│   ├── config/StepsLoader.java           # Parses steps.yaml
│   └── engine/TestEngine.java            # Orchestrates everything
├── test-cases/
│   └── TC001_sample/
│       ├── steps.yaml
│       ├── step_01.png
│       └── step_02.png
└── src/test/java/com/intimgdr/mvp/
    └── SampleTest.java
```

---

## Creating a new test case

1. Create a folder under `test-cases/`, e.g. `test-cases/TC002_my_workflow/`.
2. Add annotated PNG screenshots named however you like (e.g. `step_01.png`, `open_menu.png`).
3. Create `steps.yaml` in that folder:

```yaml
steps:
  - image: step_01.png
    action: CLICK

  - image: step_02.png
    action: DOUBLE_CLICK

  - image: step_03.png
    action: RIGHT_CLICK

  - image: step_04.png
    action: HOLD

  - image: step_05.png
    action: RELEASE
```

4. Update `SampleTest.java` to point at your new folder, or add a new `@Test` method.

---

## Running the tests

```bash
mvn test
```

Make sure Intimgdr (or the target application) is open and visible on screen before running.

---

## Supported actions

| Action         | Behaviour                                                   |
|----------------|-------------------------------------------------------------|
| `CLICK`        | Single left-click at the detected marker position           |
| `DOUBLE_CLICK` | Two left-clicks in quick succession                         |
| `RIGHT_CLICK`  | Single right-click                                          |
| `HOLD`         | Press and hold left button — does **not** release           |
| `RELEASE`      | Release left button — use after a `HOLD` step               |

### HOLD + RELEASE (click-and-drag)

These two actions work as a pair to simulate drag operations:

```yaml
steps:
  - image: drag_start.png
    action: HOLD

  - image: drag_end.png
    action: RELEASE
```

`HOLD` moves to the start position and presses the mouse button. `RELEASE` moves to the end position and releases it. This simulates a human drag gesture.

---

## Troubleshooting

### Marker not detected

- **Wrong shade of green** — use pure `#00FF00` or `#00CC00`. Avoid dark greens, lime greens with low saturation, or any colour with a green channel mixed with strong red.
- **Circle too small** — the minimum contour area is 30 px². Make the circle at least 6×6 pixels.
- **JPEG compression** — save screenshots as PNG, not JPEG. JPEG compression alters pixel colours and can break the HSV filter.
- Enable DEBUG logging to see centroid coordinates: change the `com.intimgdr.mvp` logger level to `DEBUG` in `src/main/resources/logback.xml`.

### Clicks landing in the wrong place

The framework scales marker coordinates proportionally from image resolution to screen resolution. If your screenshot was taken at a different resolution than your current display, the mapping will be off. Always take screenshots at your actual screen resolution.

### Intimgdr does not respond to clicks

Increase the post-action delay. Pass a larger value to the `TestEngine` constructor (milliseconds):

```java
TestEngine engine = new TestEngine(800); // 800ms between steps
```
