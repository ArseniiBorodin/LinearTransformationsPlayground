package app.render;

import app.math.dim3.Vec3;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import app.math.dim2.Mat2;
import app.math.dim2.Vec2;

public final class Renderer2D {

    // visibility toggles for vectors and grids
    public boolean showVector = true;
    public boolean showAv = true;
    public boolean showBv = false;
    public boolean showBAv = true;
    public boolean showOriginalGrid = true;
    public boolean showAfterA = true;
    public boolean showAfterBA = true;
    public boolean showVectors = true;
    public boolean showDetA = false;
    public boolean showDetB = false;
    public boolean showDetBA = false;


    // grid configuration
    public int gridRange = 12;
    public double gridStep = 1.0;


    public void render(GraphicsContext g, Camera2D c, Mat2 A, Mat2 B, Vec2 v, double animT, Mode mode)
    {
        // clear canvas
        g.clearRect(0, 0, g.getCanvas().getWidth(), g.getCanvas().getHeight());

        // background and axes
        drawBackground(g);
        drawAxes(g, c);

        // matrices
        Mat2 I = Mat2.I();
        Mat2 BA = B.mul(A);

        // current transform matrix depending on mode
        Mat2 M = switch (mode) {
            case STATIC_A -> A;
            case STATIC_BA -> BA;
            case ANIM_A_THEN_B -> {
                // animate A first, then B
                if (animT <= 1.0) yield A.lerpWithIdentity(animT);
                double t2 = Math.min(1.0, animT - 1.0);
                yield B.lerpWithIdentity(t2).mul(A);
            }
        };

        // draw original grid
        if (showOriginalGrid) {
            g.setLineWidth(1.0);
            g.setGlobalAlpha(0.55);
            g.setStroke(javafx.scene.paint.Color.rgb(160,160,160));
            drawGrid(g, c, I);
        }

        // grid after applying A
        if (showAfterA && (mode == Mode.STATIC_A || mode == Mode.ANIM_A_THEN_B)) {
            g.setLineWidth(1.5);
            g.setGlobalAlpha(0.85);
            g.setStroke(javafx.scene.paint.Color.rgb(90,180,255));
            drawGrid(g, c, (mode == Mode.STATIC_A) ? A : M);
        }

        // grid after applying BA
        if (showAfterBA && (mode == Mode.STATIC_BA)) {
            g.setLineWidth(1.5);
            g.setGlobalAlpha(0.85);
            g.setStroke(javafx.scene.paint.Color.rgb(255,140,90));
            drawGrid(g, c, BA);
        }

        // draw basis vectors and animated transforms
        if (showVectors) {
            g.setGlobalAlpha(1.0);
            drawVectors(g, c, A, BA, M, mode);
            drawVectorTransforms(g, c, A, B, v, mode, animT);
        }

        // determinant parallelogram visualization
        if (showDetA) {
            g.setGlobalAlpha(0.22);
            drawDetParallelogram(g, c, A);
        }

        if (showDetB) {
            g.setGlobalAlpha(0.22);
            drawDetParallelogram(g, c, B);
        }

        if (showDetBA) {
            g.setGlobalAlpha(0.22);
            drawDetParallelogram(g, c, BA);
        }

        g.setGlobalAlpha(1.0);


        // HUD overlay text
        drawHUD(g, A, B, BA, mode, animT);
    }

    private void drawBackground(GraphicsContext g) {
        // draw dark background
        g.setGlobalAlpha(1.0);
        g.setFill(javafx.scene.paint.Color.rgb(15, 16, 18));
        g.fillRect(0,0,g.getCanvas().getWidth(), g.getCanvas().getHeight());
    }

    private void drawAxes(GraphicsContext g, Camera2D vp) {

        var O = new Vec2(0,0);

        // draw coordinate axes
        g.setGlobalAlpha(0.9);
        g.setStroke(javafx.scene.paint.Color.rgb(230,230,230));
        g.setLineWidth(2.0);

        Vec2 xEndWorld = new Vec2(20, 0);
        Vec2 yEndWorld = new Vec2(0, 20);

        Arrow.draw(g, vp, O, xEndWorld);
        Arrow.draw(g, vp, O, yEndWorld);

        // project endpoints to screen space
        Vec2 xEnd = vp.worldToScreen(xEndWorld);
        Vec2 yEnd = vp.worldToScreen(yEndWorld);

        // axis labels
        g.setFill(javafx.scene.paint.Color.rgb(245,245,245));
        g.setFont(Font.font("Consolas", 14));

        g.fillText("x", xEnd.x() + 6, xEnd.y() - 6);
        g.fillText("y", yEnd.x() + 6, yEnd.y() - 6);
    }

    private void drawGrid(GraphicsContext g, Camera2D vp, Mat2 M) {
        // draw vertical and horizontal grid lines
        int range = gridRange;
        double step = gridStep;

        for (int k = -range; k <= range; k++) {
            Vec2 p1 = new Vec2(k*step, -range*step);
            Vec2 p2 = new Vec2(k*step,  range*step);
            drawSeg(g, vp, M.mul(p1), M.mul(p2));
        }

        for (int k = -range; k <= range; k++) {
            Vec2 p1 = new Vec2(-range*step, k*step);
            Vec2 p2 = new Vec2( range*step, k*step);
            drawSeg(g, vp, M.mul(p1), M.mul(p2));
        }
    }

    private void drawSeg(GraphicsContext g, Camera2D vp, Vec2 w1, Vec2 w2) {
        // draw transformed line segment
        Vec2 s1 = vp.worldToScreen(w1);
        Vec2 s2 = vp.worldToScreen(w2);
        g.strokeLine(s1.x(), s1.y(), s2.x(), s2.y());
    }

    private void drawVectors(GraphicsContext g, Camera2D vp, Mat2 A, Mat2 BA, Mat2 M, Mode mode) {
        // draw basis vectors
        Vec2 O = new Vec2(0,0);

        g.setStroke(javafx.scene.paint.Color.rgb(120,255,140));
        g.setLineWidth(3.0);
        Arrow.draw(g, vp, O, A.col1());
        Arrow.draw(g, vp, O, A.col2());

        // BA vectors
        if (mode == Mode.STATIC_BA) {
            g.setStroke(javafx.scene.paint.Color.rgb(255,180,120));
            Arrow.draw(g, vp, O, BA.col1());
            Arrow.draw(g, vp, O, BA.col2());
        }

        // animated vectors
        if (mode == Mode.ANIM_A_THEN_B) {
            g.setStroke(javafx.scene.paint.Color.rgb(255,255,255));
            g.setLineWidth(2.5);
            Arrow.draw(g, vp, O, M.col1());
            Arrow.draw(g, vp, O, M.col2());
        }
    }

    private void drawHUD(GraphicsContext g, Mat2 A, Mat2 B, Mat2 BA, Mode mode, double animT) {
        // on-screen information text
        g.setGlobalAlpha(1.0);
        g.setFill(javafx.scene.paint.Color.rgb(245,245,245));
        g.setFont(Font.font("Consolas", 16));

        String m = switch (mode) {
            case STATIC_A -> "Mode: Show A";
            case STATIC_BA -> "Mode: Show B·A";
            case ANIM_A_THEN_B -> "Mode: Animate (I→A→B·A), t=" + String.format("%.2f", animT);
        };

        String line1 = m;
        String line2 = "A det=" + fmt(A.det()) + "   B det=" + fmt(B.det()) + "   (B·A) det=" + fmt(BA.det());
        String line3 = "Tip: drag green vector tips to change columns of A. Wheel=zoom, RMB drag=pan.";

        g.fillText(line1, 16, 28);
        g.fillText(line2, 16, 52);
        g.fillText(line3, 16, 76);
    }

    private String fmt(double v) {
        return String.format("%.4f", v);
    }

    public enum Mode {
        STATIC_A,
        STATIC_BA,
        ANIM_A_THEN_B
    }

    private void drawDetParallelogram(GraphicsContext g, Camera2D vp, Mat2 A) {
        // determinant parallelogram vertices
        var O = new Vec2(0, 0);
        var c1 = A.col1();
        var c2 = A.col2();
        var c12 = c1.add(c2);

        // project to screen
        var p0 = vp.worldToScreen(O);
        var p1 = vp.worldToScreen(c1);
        var p2 = vp.worldToScreen(c12);
        var p3 = vp.worldToScreen(c2);

        // color based on determinant sign
        if (A.det() >= 0) {
            g.setFill(javafx.scene.paint.Color.rgb(90, 180, 255));
        } else {
            g.setFill(javafx.scene.paint.Color.rgb(255, 140, 90));
        }

        double[] xs = { p0.x(), p1.x(), p2.x(), p3.x() };
        double[] ys = { p0.y(), p1.y(), p2.y(), p3.y() };

        // fill parallelogram
        g.fillPolygon(xs, ys, 4);

        // outline
        g.setGlobalAlpha(0.9);
        g.setStroke(javafx.scene.paint.Color.rgb(245, 245, 245));
        g.setLineWidth(1.8);
        g.strokePolygon(xs, ys, 4);
    }

    private void drawVectorTransforms(GraphicsContext g, Camera2D vp, Mat2 A, Mat2 B, Vec2 v, Mode mode, double animT) {
        // vector transform visualization
        var O = new Vec2(0,0);
        Mat2 BA = B.mul(A);

        Mat2 M = switch (mode) {
            case STATIC_A -> A;
            case STATIC_BA -> BA;
            case ANIM_A_THEN_B -> {
                if (animT <= 1.0) yield A.lerpWithIdentity(animT);
                double t2 = Math.min(1.0, animT - 1.0);
                yield B.lerpWithIdentity(t2).mul(A);
            }
        };

        g.setLineWidth(3.0);
        g.setGlobalAlpha(1.0);

        if (showVector) {
            g.setStroke(javafx.scene.paint.Color.rgb(245,245,245));
            Arrow.draw(g, vp, O, v);
        }

        if (showAv) {
            g.setStroke(javafx.scene.paint.Color.rgb(90,180,255));
            Arrow.draw(g, vp, O, A.mul(v));
        }

        if (showBv) {
            g.setStroke(javafx.scene.paint.Color.rgb(200,170,255));
            Arrow.draw(g, vp, O, B.mul(v));
        }

        if (showBAv) {
            var tv = (mode == Mode.ANIM_A_THEN_B) ? M.mul(v) : BA.mul(v);
            g.setStroke(javafx.scene.paint.Color.rgb(255,140,90));
            Arrow.draw(g, vp, O, tv);
        }
    }
}
