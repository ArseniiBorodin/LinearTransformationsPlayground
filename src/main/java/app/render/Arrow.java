package app.render;

import javafx.scene.canvas.GraphicsContext;
import app.math.dim2.Vec2;
import app.math.dim3.Vec3;

public final class Arrow {
    private Arrow() {}

    // ===== 2D (world -> screen via Viewport) =====
    public static void draw(GraphicsContext g, Camera2D vp, Vec2 fromW, Vec2 toW) {
        drawScreen(g, vp.worldToScreen(fromW), vp.worldToScreen(toW));
    }

    // ===== 3D (world -> screen via Camera3D) =====
    public static void draw(GraphicsContext g, Camera3D cam, Vec3 fromW, Vec3 toW) {
        Vec2 fromS = cam.project(fromW);
        Vec2 toS   = cam.project(toW);
        drawScreen(g, fromS, toS);
    }

    public static void drawScreen(GraphicsContext g, Vec2 from, Vec2 to) {
        g.strokeLine(from.x(), from.y(), to.x(), to.y());

        double dx = to.x() - from.x();
        double dy = to.y() - from.y();
        double len = Math.hypot(dx, dy);
        if (len < 1e-6) return;

        double ux = dx / len;
        double uy = dy / len;

        double headLen = 12;
        double headAng = Math.toRadians(25);

        double cos = Math.cos(headAng);
        double sin = Math.sin(headAng);

        // rotate by +ang and -ang in screen space
        double lx =  cos*ux - sin*uy;
        double ly =  sin*ux + cos*uy;

        double rx =  cos*ux + sin*uy;
        double ry = -sin*ux + cos*uy;

        double x1 = to.x() - headLen * lx;
        double y1 = to.y() - headLen * ly;
        double x2 = to.x() - headLen * rx;
        double y2 = to.y() - headLen * ry;

        g.strokeLine(to.x(), to.y(), x1, y1);
        g.strokeLine(to.x(), to.y(), x2, y2);
    }
}
