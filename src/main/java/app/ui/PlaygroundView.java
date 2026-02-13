package app.ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import app.math.dim2.Mat2;
import app.math.dim2.Vec2;
import app.math.dim3.Mat3;
import app.math.dim3.Vec3;
import app.render.Camera2D;
import app.render.Camera3D;
import app.render.Renderer2D;
import app.render.Renderer3D;

public final class PlaygroundView extends BorderPane {

    // ---------- UI ----------
    private final Canvas canvas = new Canvas(800, 600);
    private final MatrixPanel panel = new MatrixPanel();

    private final StackPane left = new StackPane(canvas);
    private final ScrollPane rightScroll = new ScrollPane(panel);
    private final SplitPane split = new SplitPane(left, rightScroll);


    // ---------- V ----------
    private Vec2 v2 = new Vec2(1,1);
    private Vec3 v3 = new Vec3(1,1,1);


    // ---------- 2D ----------
    private final Camera2D vp2 = new Camera2D();
    private final Renderer2D renderer2 = new Renderer2D();
    private Mat2 A2 = Mat2.I();
    private Mat2 B2 = Mat2.I();

    private DragTarget2D dragTarget2D = DragTarget2D.NONE;
    private boolean panning2D = false;

    // ---------- 3D ----------
    private final Camera3D cam3 = new Camera3D();
    private final Renderer3D renderer3 = new Renderer3D();
    private Mat3 A3 = Mat3.I();
    private Mat3 B3 = Mat3.I();

    private DragTarget3D dragTarget3D = DragTarget3D.NONE;
    private boolean rotating3D = false;
    private boolean panning3D = false;

    // ---------- shared ----------
    private double lastMouseX, lastMouseY;

    private boolean playing = false;
    private double animT = 0.0;

    public PlaygroundView() {
        // ----- layout (SplitPane) -----
        left.setAlignment(Pos.CENTER);
        left.setStyle("-fx-background-color: #0f1012;");

        rightScroll.setFitToWidth(true);
        rightScroll.setFitToHeight(false);
        rightScroll.setPannable(true);
        rightScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rightScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        rightScroll.setStyle("-fx-background: #1e1f22; -fx-background-color: #1e1f22;");


        split.setDividerPositions(0.72);
        split.setStyle("-fx-background-color: transparent;");
        setCenter(split);

        // canvas always matches left area size -> divider moves both ways нормально
        canvas.widthProperty().bind(left.widthProperty());
        canvas.heightProperty().bind(left.heightProperty());



        // update 2D camera size on canvas resize
        canvas.widthProperty().addListener((obs, o, n) -> {
            vp2.setSize(canvas.getWidth(), canvas.getHeight());
            redraw();
        });
        canvas.heightProperty().addListener((obs, o, n) -> {
            vp2.setSize(canvas.getWidth(), canvas.getHeight());
            redraw();
        });

        // initial
        vp2.setSize(canvas.getWidth(), canvas.getHeight());

        left.setMinWidth(200);
        rightScroll.setMinWidth(260);


        // ----- wire panel -> state -----
        panel.setOnChanged(v -> {
            // 2D matrices
            A2 = panel.getA();
            B2 = panel.getB();

            // 3D matrices
            A3 = panel.getA3();
            B3 = panel.getB3();

            // toggles (mirror to both renderers)
            v2 = panel.getV2();
            v3 = panel.getV3();

            renderer2.showVector = panel.showVector.isSelected();
            renderer2.showAv = panel.showAv.isSelected();
            renderer2.showBv = panel.showBv.isSelected();
            renderer2.showBAv = panel.showBAv.isSelected();
            renderer2.showOriginalGrid = panel.showStandardBasisGrid.isSelected();
            renderer2.showAfterA = panel.showAfterA.isSelected();
            renderer2.showAfterBA = panel.showAfterBA.isSelected();
            renderer2.showVectors = panel.showVectors.isSelected();
            renderer2.showDetA = panel.showDetA.isSelected();
            renderer2.showDetB = panel.showDetB.isSelected();
            renderer2.showDetBA = panel.showDetBA.isSelected();

            renderer3.showVector = panel.showVector.isSelected();
            renderer3.showAv = panel.showAv.isSelected();
            renderer3.showBv = panel.showBv.isSelected();
            renderer3.showBAv = panel.showBAv.isSelected();
            renderer3.showOriginalGrid = panel.showStandardBasisGrid.isSelected();
            renderer3.showAfterA = panel.showAfterA.isSelected();
            renderer3.showAfterBA = panel.showAfterBA.isSelected();
            renderer3.showVectors = panel.showVectors.isSelected();
            renderer3.showDetA = panel.showDetA.isSelected();
            renderer3.showDetB = panel.showDetB.isSelected();
            renderer3.showDetBA = panel.showDetBA.isSelected();

            animT = panel.animSlider.getValue();
            redraw();
        });

        panel.playBtn.setOnAction(e -> {
            playing = true;
            animT = 0.0;
            panel.animSlider.setValue(animT);
        });

        panel.resetBtn.setOnAction(e -> {
            // reset 2D camera
            vp2.setPan(0, 0);
            vp2.setZoom(80);

            // reset 3D camera
            cam3.yaw = Math.toRadians(35);
            cam3.pitch = Math.toRadians(20);
            cam3.distance = 8.0;
            cam3.zoomPx = 80.0;
            cam3.panX = 0.0;
            cam3.panY = 0.0;

            redraw();
        });

        // ----- camera -----
        panel.resetAllBtn.setOnAction(e -> {
            panel.applyDefaults();

            // reset 2D camera
            vp2.setPan(0, 0);
            vp2.setZoom(80);

            // reset 3D camera
            cam3.yaw = Math.toRadians(35);
            cam3.pitch = Math.toRadians(20);
            cam3.distance = 8.0;
            cam3.zoomPx = 80.0;
            cam3.panX = 0.0;
            cam3.panY = 0.0;

            // sync local state from panel (на всякий)
            A2 = panel.getA();
            B2 = panel.getB();
            A3 = panel.getA3();
            B3 = panel.getB3();
            v2 = panel.getV2();
            v3 = panel.getV3();

            animT = panel.animSlider.getValue();
            redraw();
        });


        // ----- mouse -----
        setupMouse();

        // ----- animation timer -----
        new AnimationTimer() {
            long last = -1;
            @Override public void handle(long now) {
                if (last < 0) last = now;
                double dt = (now - last) / 1e9;
                last = now;

                if (playing) {
                    animT += dt * 0.65;
                    if (animT >= 2.0) {
                        animT = 2.0;
                        playing = false;
                    }
                    panel.animSlider.setValue(animT);
                    redraw();
                }
            }
        }.start();

        redraw();
    }

    private boolean is3D() {
        return panel.is3D();
    }

    private void redraw() {
        GraphicsContext g = canvas.getGraphicsContext2D();

        if (!is3D()) {
            // ----- 2D render -----
            var mode = switch (panel.getModeIndex()) {
                case 0 -> Renderer2D.Mode.STATIC_A;
                case 1 -> Renderer2D.Mode.STATIC_BA;
                default -> Renderer2D.Mode.ANIM_A_THEN_B;
            };
            renderer2.render(g, vp2, A2, B2, v2, animT, mode);
            drawDragHandles2D(g);
            drawModeBadge(g, "2D");
        } else {
            // ----- 3D render -----
            var mode = switch (panel.getModeIndex()) {
                case 0 -> Renderer3D.Mode.STATIC_A;
                case 1 -> Renderer3D.Mode.STATIC_BA;
                default -> Renderer3D.Mode.ANIM_A_THEN_B;
            };
            renderer3.render(g, cam3, A3, B3, v3, animT, mode);
            drawModeBadge(g, "3D");
        }
    }

    private void drawModeBadge(GraphicsContext g, String text) {
        g.setGlobalAlpha(1.0);
        g.setFill(javafx.scene.paint.Color.rgb(245, 245, 245));
        g.fillText("Mode: " + text, 16, canvas.getHeight() - 16);
    }

    // ---------- 2D: drag handles ----------
    private void drawDragHandles2D(GraphicsContext g) {
        var c1 = vp2.worldToScreen(A2.col1());
        var c2 = vp2.worldToScreen(A2.col2());
        Vec2 vs = null;
        if (renderer2.showVector) {
            vs = vp2.worldToScreen(v2);
        }

        g.setFill(javafx.scene.paint.Color.rgb(120, 255, 140));
        g.fillOval(c1.x() - 6, c1.y() - 6, 12, 12);
        g.fillOval(c2.x() - 6, c2.y() - 6, 12, 12);

        // vector v handle (end point of v)
        if (vs != null) {
            g.setFill(javafx.scene.paint.Color.rgb(255, 210, 120));
            g.fillOval(vs.x() - 6, vs.y() - 6, 12, 12);
        }

        g.setFill(javafx.scene.paint.Color.rgb(245, 245, 245));
        g.fillText("A·e1", c1.x() + 8, c1.y() - 8);
        g.fillText("A·e2", c2.x() + 8, c2.y() - 8);
        if (vs != null) g.fillText("v", vs.x() + 8, vs.y() - 8);
    }

    // ---------- mouse handling ----------
    private void setupMouse() {
        canvas.setOnMousePressed(e -> {
            lastMouseX = e.getX();
            lastMouseY = e.getY();

            if (!is3D()) {
                // 2D
                if (e.getButton() == MouseButton.SECONDARY) {
                    panning2D = true;
                    return;
                }

                Vec2 c1s = vp2.worldToScreen(A2.col1());
                Vec2 c2s = vp2.worldToScreen(A2.col2());
                Vec2 vs = renderer2.showVector ? vp2.worldToScreen(v2) : null;

                // priority: vector v, then basis columns
                if (vs != null && dist2(e.getX(), e.getY(), vs.x(), vs.y()) <= 12 * 12) {
                    dragTarget2D = DragTarget2D.VEC;
                } else if (dist2(e.getX(), e.getY(), c1s.x(), c1s.y()) <= 12 * 12) {
                    dragTarget2D = DragTarget2D.A_COL1;
                } else if (dist2(e.getX(), e.getY(), c2s.x(), c2s.y()) <= 12 * 12) {
                    dragTarget2D = DragTarget2D.A_COL2;
                } else {
                    dragTarget2D = DragTarget2D.NONE;
                }
            } else {
                // 3D
                if (e.getButton() == MouseButton.PRIMARY) rotating3D = true;
                if (e.getButton() == MouseButton.SECONDARY) panning3D = true;
            }
        });

        canvas.setOnMouseDragged(e -> {
            double dx = e.getX() - lastMouseX;
            double dy = e.getY() - lastMouseY;
            lastMouseX = e.getX();
            lastMouseY = e.getY();

            if (!is3D()) {
                // 2D pan
                if (panning2D) {
                    vp2.panByScreenDelta(dx, dy);
                    redraw();
                    return;
                }

                // 2D drag handles
                if (dragTarget2D != DragTarget2D.NONE) {
                    Vec2 w = vp2.screenToWorld(new Vec2(e.getX(), e.getY()));

                    if (dragTarget2D == DragTarget2D.VEC) {
                        v2 = w;
                        panel.setV2(v2);
                        redraw();
                        return;
                    }

                    // drag matrix A columns
                    var col1 = A2.col1();
                    var col2 = A2.col2();

                    if (dragTarget2D == DragTarget2D.A_COL1) col1 = w;
                    if (dragTarget2D == DragTarget2D.A_COL2) col2 = w;

                    A2 = Mat2.fromCols(col1, col2);
                    panel.setA(A2);
                    redraw();
                }
            } else {
                // 3D rotate/pan
                if (rotating3D) {
                    double k = 0.008;
                    cam3.yaw += dx * k;
                    cam3.pitch += dy * k;

                    // clamp pitch
                    double lim = Math.toRadians(85);
                    cam3.pitch = clamp(cam3.pitch, -lim, lim);

                    redraw();
                } else if (panning3D) {
                    cam3.panX += dx;
                    cam3.panY += dy;
                    redraw();
                }
            }
        });

        canvas.setOnMouseReleased(e -> {
            // 2D
            panning2D = false;
            dragTarget2D = DragTarget2D.NONE;

            // 3D
            rotating3D = false;
            panning3D = false;
        });

        canvas.setOnScroll(e -> {
            if (!is3D()) {
                double factor = (e.getDeltaY() > 0) ? 1.08 : 1.0 / 1.08;
                vp2.zoomAt(factor, new Vec2(e.getX(), e.getY()));
                redraw();
            } else {
                double factor = (e.getDeltaY() > 0) ? 1.08 : 1.0 / 1.08;
                cam3.zoomPx = clamp(cam3.zoomPx * factor, 10, 400);
                redraw();
            }
        });
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static double dist2(double x1, double y1, double x2, double y2) {
        double dx = x1 - x2, dy = y1 - y2;
        return dx * dx + dy * dy;
    }

    private enum DragTarget2D { NONE, A_COL1, A_COL2, VEC }
    private enum DragTarget3D { NONE, COL1, COL2, COL3, VEC }

}
