package net.pufferlab.primal.utils;

import org.joml.Vector3f;

public class Line {

    public Vector3f a;
    public Vector3f b;
    public static float range = 0.02F;

    public Line(Vector3f a, Vector3f b) {
        this.a = new Vector3f(a);
        this.b = new Vector3f(b);
    }

    public boolean isClose(Line line) {

        boolean direct = Mth.roughlyEquals(this.a.x, line.a.x, range) && Mth.roughlyEquals(this.a.y, line.a.y, range)
            && Mth.roughlyEquals(this.a.z, line.a.z, range)
            &&

            Mth.roughlyEquals(this.b.x, line.b.x, range)
            && Mth.roughlyEquals(this.b.y, line.b.y, range)
            && Mth.roughlyEquals(this.b.z, line.b.z, range);

        if (direct) return true;

        boolean reversed = Mth.roughlyEquals(this.a.x, line.b.x, range) && Mth.roughlyEquals(this.a.y, line.b.y, range)
            && Mth.roughlyEquals(this.a.z, line.b.z, range)
            &&

            Mth.roughlyEquals(this.b.x, line.a.x, range)
            && Mth.roughlyEquals(this.b.y, line.a.y, range)
            && Mth.roughlyEquals(this.b.z, line.a.z, range);

        return reversed;
    }
}
