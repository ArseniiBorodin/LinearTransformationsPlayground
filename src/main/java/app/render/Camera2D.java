package app.render;


import app.math.dim2.Vec2;

public final class Camera2D {
    private double zoom = 80.0; // pixels per 1 world unit
    private double panX = 0.0;  // world units
    private double panY = 0.0;

    private double widthPx = 800;
    private double heightPx = 600;

    public void setSize(double w, double h) {
        this.widthPx = w;
        this.heightPx = h;
    }

    // world -> screen (px), y axis up in world
    public Vec2 worldToScreen(Vec2 w) {
        double sx = (w.x() - panX) * zoom + widthPx / 2.0;
        double sy = heightPx / 2.0 - (w.y() - panY) * zoom;
        return new Vec2(sx, sy);
    }

    // screen -> world
    public Vec2 screenToWorld(Vec2 s) {
        double wx = (s.x() - widthPx / 2.0) / zoom + panX;
        double wy = (heightPx / 2.0 - s.y()) / zoom + panY;
        return new Vec2(wx, wy);
    }

    public double getZoom() { return zoom; }
    public void setZoom(double z) { zoom = Math.max(10.0, Math.min(400.0, z)); }

    public void zoomAt(double factor, Vec2 screenPoint) {
        double oldZoom = zoom;
        double newZoom = Math.max(10.0, Math.min(400.0, zoom * factor));
        if (newZoom == oldZoom) return;

        // keep world point under cursor fixed
        Vec2 before = screenToWorld(screenPoint);
        zoom = newZoom;
        Vec2 after = screenToWorld(screenPoint);

        panX += (before.x() - after.x());
        panY += (before.y() - after.y());
    }

    public void panByScreenDelta(double dxPx, double dyPx) {
        // convert pixel delta to world delta
        panX -= dxPx / zoom;
        panY += dyPx / zoom;
    }

    public double getPanX() { return panX; }
    public double getPanY() { return panY; }
    public void setPan(double x, double y) { panX = x; panY = y; }
}
