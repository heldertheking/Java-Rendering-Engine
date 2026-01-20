package util;

import java.util.Objects;

public record Vector3(double x, double y, double z) {
    public Vector3 scale(double s) {
        return new Vector3(this.x * s, this.y * s, this.z * s);
    }

    public Vector3 scale(Vector3 v) {
        return new Vector3(this.x * v.x, this.y * v.y, this.z * v.z);
    }

    public Vector3 scale(double sx, double sy, double sz) {
        return new Vector3(this.x * sx, this.y * sy, this.z * sz);
    }

    public Vector3 add(Vector3 v) {
        return new Vector3(this.x + v.x, this.y + v.y, this.z + v.z);
    }

    public Vector3 zero() {
        return new Vector3(0, 0, 0);
    }

    public static Vector3 of(double x, double y, double z) {
        return new Vector3(x, y, z);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Vector3 vector3 = (Vector3) o;
        return Double.compare(x, vector3.x) == 0 && Double.compare(y, vector3.y) == 0 && Double.compare(z, vector3.z) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, z);
    }
}
