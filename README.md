# Matrix Visualizer (2D/3D) — JavaFX

Interactive visualizer for linear transformations in 2D and 3D.
You can edit matrices A and B, animate transforms, and visualize grids, basis vectors, and vector transforms.

## Features
- 2D and 3D modes (switchable in UI)
- Matrices A and B (editable)
- Modes:
    - Static A
    - Static B·A
    - Animate I → A → B·A
- Visual layers:
    - Original grid
    - Grid after A
    - Grid after B·A
    - Basis vectors (columns of A / columns of B·A / animated columns)
    - Determinant area/volume visualization
- Vector visualization:
    - v
    - A·v
    - B·v
    - B·A·v (or animated result)

## Controls
### View toggles
- Standard basis grid / After A / After B·A / Basis vectors / Det area

### Vector toggles
- Show vector v
- Show A·v
- Show B·v
- Show B·A·v

### Camera
- 2D: wheel = zoom, RMB drag = pan (and any other bindings you implemented)
- 3D: LMB drag = rotate, RMB drag = pan, wheel = zoom

### Animation
- Slider `t` in range [0..2]
    - t ∈ [0..1] : I → A
    - t ∈ [1..2] : A → B·A

## Matrix and vector dimensions (important)
We treat vectors as **column vectors** (n×1).

- If A is (m×n), then A·v is defined only if **v has n rows**.
- If B is (p×q), then B·v is defined only if **v has q rows**.
- For B·A·v:
    - first A·v requires v to have **cols(A)** rows,
    - then B·(A·v) requires **cols(B) = rows(A)**.

So for B·A·v the vector length must be:
- **rows(v) = cols(A)**,
  and additionally matrices must satisfy:
- **cols(B) = rows(A)**.

(If you want A·B·v instead, then rows(v) must be cols(B).)

## Build & Run
Requirements:
- JDK 17+ (or your project’s JDK)
- JavaFX (configured via Maven/Gradle)

Typical Maven run:
- `mvn clean javafx:run`

If you use Gradle:
- `./gradlew run`

## Project structure (example)
- `app/ui` — UI panels (matrix/vector inputs, toggles)
- `app/render` — 2D/3D renderers
- `app/math` — vector/matrix math (Mat2/Mat3, Vec2/Vec3)
