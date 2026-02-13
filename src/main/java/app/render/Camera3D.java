package app.render;


import app.math.dim2.Vec2;
import app.math.dim3.Vec3;

public final class Camera3D {
    public double yaw = Math.toRadians(35);   // around Y
    public double pitch = Math.toRadians(20); // around X
    public double distance = 8.0;             // for perspective
    public double zoomPx = 80.0;              // pixels per unit
    public double panX = 0.0, panY = 0.0;     // screen-space pan in px

    private double widthPx = 800.0;
    private double heightPx = 600.0;

    public void setSize(double w, double h) {
        this.widthPx = w;
        this.heightPx = h;
    }

    public double getWidthPx()  { return widthPx; }
    public double getHeightPx() { return heightPx; }

    public Vec3 rotate(Vec3 v){
        // yaw (Y)
        double cy = Math.cos(yaw), sy = Math.sin(yaw);
        double x1 =  cy*v.x() + sy*v.z();
        double z1 = -sy*v.x() + cy*v.z();
        double y1 = v.y();

        // pitch (X)
        double cx = Math.cos(pitch), sx = Math.sin(pitch);
        double y2 =  cx*y1 - sx*z1;
        double z2 =  sx*y1 + cx*z1;
        double x2 = x1;

        return new Vec3(x2,y2,z2);
    }

    public Vec2 project(Vec3 world, double wPx, double hPx){
        Vec3 v = rotate(world);

        double z = v.z() + distance;
        double f = (z <= 0.001) ? 1000 : (distance / z);

        double sx = (v.x() * f) * zoomPx + wPx/2.0 + panX;
        double sy = hPx/2.0 - (v.y() * f) * zoomPx + panY;
        return new Vec2(sx, sy);
    }

    public Vec2 project(Vec3 world){
        return project(world, widthPx, heightPx);
    }
}
