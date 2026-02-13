package app.render;

import javafx.scene.canvas.GraphicsContext;
import app.math.dim2.Vec2;
import app.math.dim3.Mat3;
import app.math.dim3.Vec3;

public final class Renderer3D {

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


    public int range = 3; // cube spans from -range..range
    public double step = 1.0;

    public enum Mode { STATIC_A, STATIC_BA, ANIM_A_THEN_B }

    public void render(GraphicsContext g, Camera3D cam, Mat3 A, Mat3 B, Vec3 v, double animT, Mode mode)
    {
        double W = g.getCanvas().getWidth();
        double H = g.getCanvas().getHeight();
        cam.setSize(W, H);

        g.setFill(javafx.scene.paint.Color.rgb(15,16,18));
        g.fillRect(0,0,W,H);

        Mat3 I = Mat3.I();
        Mat3 BA = B.mul(A);

        Mat3 M = switch (mode){
            case STATIC_A -> A;
            case STATIC_BA -> BA;
            case ANIM_A_THEN_B -> {
                // animate A first, then B
                if (animT <= 1.0) yield A.lerpWithIdentity(animT);
                double t2 = Math.min(1.0, animT - 1.0);
                yield B.lerpWithIdentity(t2).mul(A);
            }
        };

        if (showOriginalGrid){
            // draw original grid
            g.setGlobalAlpha(0.45);
            g.setStroke(javafx.scene.paint.Color.rgb(160,160,160));
            drawGrid(g, cam, I);
        }

        if (showAfterA && (mode == Mode.STATIC_A || mode == Mode.ANIM_A_THEN_B)){
            // grid after applying A
            g.setGlobalAlpha(0.85);
            g.setStroke(javafx.scene.paint.Color.rgb(90,180,255));
            drawGrid(g, cam, M);
        }

        if (showAfterBA && mode == Mode.STATIC_BA){
            // grid after applying BA
            g.setGlobalAlpha(0.85);
            g.setStroke(javafx.scene.paint.Color.rgb(255,140,90));
            drawGrid(g, cam, BA);
        }

        g.setGlobalAlpha(1.0);

        // draw coordinate axes
        drawAxes(g, cam);

        if (showVectors){
            var O = new Vec3(0,0,0);

            // draw A column vectors
            g.setStroke(javafx.scene.paint.Color.rgb(120,255,140));
            g.setLineWidth(2.8);
            Arrow.draw(g, cam, O, A.col1());
            Arrow.draw(g, cam, O, A.col2());
            Arrow.draw(g, cam, O, A.col3());

            // draw vector transformations
            drawVectorTransforms(g, cam, A, B, BA, M, v, mode);
        }

        // HUD text
        g.setFill(javafx.scene.paint.Color.rgb(245,245,245));
        g.fillText("3D mode: det(A)=" + String.format("%.4f", A.det())
                + " det(B)=" + String.format("%.4f", B.det())
                + " det(BA)=" + String.format("%.4f", BA.det()), 16, 24);
        g.fillText("LMB drag=rotate, RMB drag=pan, wheel=zoom", 16, 46);
    }

    private void drawAxes(GraphicsContext g, Camera3D cam) {

        var O = new Vec3(0,0,0);

        g.setGlobalAlpha(0.9);
        g.setLineWidth(2.2);

        // axis lengths
        double axisLen = 3;
        double labelLen = 3.3;

        // draw axes
        g.setStroke(javafx.scene.paint.Color.rgb(230,230,230));
        Arrow.draw(g, cam, O, new Vec3(axisLen, 0, 0));
        Arrow.draw(g, cam, O, new Vec3(0, axisLen, 0));
        Arrow.draw(g, cam, O, new Vec3(0, 0, axisLen));

        // project label positions
        Vec2 sx = cam.project(new Vec3(labelLen, 0, 0));
        Vec2 sy = cam.project(new Vec3(0, labelLen, 0));
        Vec2 sz = cam.project(new Vec3(0, 0, labelLen));

        // draw labels with screen offset
        g.setFill(javafx.scene.paint.Color.rgb(245,245,245));

        g.fillText("x", sx.x() + 6, sx.y() - 6);
        g.fillText("y", sy.x() + 6, sy.y() - 6);
        g.fillText("z", sz.x() + 6, sz.y() - 6);
    }


    private void drawVectorTransforms(GraphicsContext g,
                                      Camera3D c,
                                      Mat3 A, Mat3 B, Mat3 BA, Mat3 M,
                                      Vec3 v,
                                      Mode mode) {
        var O = new Vec3(0,0,0);

        g.setGlobalAlpha(1.0);

        if (showVector) {
            // original vector
            g.setStroke(javafx.scene.paint.Color.rgb(245,245,245));
            g.setLineWidth(3.0);
            Arrow.draw(g, c, O, v);
        }

        if (showAv) {
            // A * v
            g.setStroke(javafx.scene.paint.Color.rgb(90,180,255));
            g.setLineWidth(3.0);
            Arrow.draw(g, c, O, A.mul(v));
        }

        if (showBv) {
            // B * v
            g.setStroke(javafx.scene.paint.Color.rgb(200,170,255));
            g.setLineWidth(2.6);
            Arrow.draw(g, c, O, B.mul(v));
        }

        if (showBAv) {
            // B * A * v (or animated result)
            var tv = (mode == Mode.ANIM_A_THEN_B) ? M.mul(v) : BA.mul(v);
            g.setStroke(javafx.scene.paint.Color.rgb(255,140,90));
            g.setLineWidth(3.2);
            Arrow.draw(g, c, O, tv);
        }

        if (showDetA) {
            g.setGlobalAlpha(0.22);
            drawDetParallelepiped(g, c, A);
        }

        if (showDetB) {
            g.setGlobalAlpha(0.22);
            drawDetParallelepiped(g, c, B);
        }

        if (showDetBA) {
            g.setGlobalAlpha(0.22);
            drawDetParallelepiped(g, c, BA);
        }

        g.setGlobalAlpha(1.0);

    }

    private void drawDetParallelepiped(GraphicsContext g, Camera3D c, Mat3 A) {
        // world vertices
        var O    = new Vec3(0, 0, 0);
        var c1   = A.col1();
        var c2   = A.col2();
        var c3   = A.col3();

        var c12  = c1.add(c2);
        var c13  = c1.add(c3);
        var c23  = c2.add(c3);
        var c123 = c1.add(c2).add(c3);

        // project to screen
        var p0   = c.project(O);
        var p1   = c.project(c1);
        var p2   = c.project(c2);
        var p3   = c.project(c12);

        var p12  = c.project(c3);
        var p23  = c.project(c23);
        var p13  = c.project(c13);
        var p123 = c.project(c123);

        // color based on determinant sign
        if (A.det() >= 0) {
            g.setFill(javafx.scene.paint.Color.rgb(90, 180, 255));
        } else {
            g.setFill(javafx.scene.paint.Color.rgb(255, 140, 90));
        }

        // ===== face fill =====

        // bottom face
        g.fillPolygon(
                new double[]{p0.x(), p1.x(), p3.x(), p2.x()},
                new double[]{p0.y(), p1.y(), p3.y(), p2.y()},
                4
        );

        // vertical face
        g.fillPolygon(
                new double[]{p0.x(), p1.x(), p13.x(), p12.x()},
                new double[]{p0.y(), p1.y(), p13.y(), p12.y()},
                4
        );

        // top face
        g.fillPolygon(
                new double[]{p12.x(), p13.x(), p123.x(), p23.x()},
                new double[]{p12.y(), p13.y(), p123.y(), p23.y()},
                4
        );

        // ===== outline =====

        g.setGlobalAlpha(0.9);
        g.setStroke(javafx.scene.paint.Color.rgb(245, 245, 245));
        g.setLineWidth(1.8);

        // bottom edges
        g.strokeLine(p0.x(), p0.y(), p1.x(), p1.y());
        g.strokeLine(p1.x(), p1.y(), p3.x(), p3.y());
        g.strokeLine(p3.x(), p3.y(), p2.x(), p2.y());
        g.strokeLine(p2.x(), p2.y(), p0.x(), p0.y());

        // top edges
        g.strokeLine(p12.x(), p12.y(), p13.x(), p13.y());
        g.strokeLine(p13.x(), p13.y(), p123.x(), p123.y());
        g.strokeLine(p123.x(), p123.y(), p23.x(), p23.y());
        g.strokeLine(p23.x(), p23.y(), p12.x(), p12.y());

        // vertical edges
        g.strokeLine(p0.x(), p0.y(), p12.x(), p12.y());
        g.strokeLine(p1.x(), p1.y(), p13.x(), p13.y());
        g.strokeLine(p2.x(), p2.y(), p23.x(), p23.y());
        g.strokeLine(p3.x(), p3.y(), p123.x(), p123.y());

        g.setGlobalAlpha(1.0);
    }

    private void drawGrid(GraphicsContext g, Camera3D cam, Mat3 M){
        int r = range;
        double s = step;

        g.setLineWidth(1.2);

        // grid lines along X
        for (int yi=-r; yi<=r; yi++){
            for (int zi=-r; zi<=r; zi++){
                Vec3 p1 = new Vec3(-r*s, yi*s, zi*s);
                Vec3 p2 = new Vec3( r*s, yi*s, zi*s);
                drawSeg(g, cam, M.mul(p1), M.mul(p2));
            }
        }

        // grid lines along Y
        for (int xi=-r; xi<=r; xi++){
            for (int zi=-r; zi<=r; zi++){
                Vec3 p1 = new Vec3(xi*s, -r*s, zi*s);
                Vec3 p2 = new Vec3(xi*s,  r*s, zi*s);
                drawSeg(g, cam, M.mul(p1), M.mul(p2));
            }
        }

        // grid lines along Z
        for (int xi=-r; xi<=r; xi++){
            for (int yi=-r; yi<=r; yi++){
                Vec3 p1 = new Vec3(xi*s, yi*s, -r*s);
                Vec3 p2 = new Vec3(xi*s, yi*s,  r*s);
                drawSeg(g, cam, M.mul(p1), M.mul(p2));
            }
        }
    }

    private void drawSeg(GraphicsContext g, Camera3D cam, Vec3 w1, Vec3 w2){
        Vec2 s1 = cam.project(w1);
        Vec2 s2 = cam.project(w2);
        g.strokeLine(s1.x(), s1.y(), s2.x(), s2.y());
    }
}
