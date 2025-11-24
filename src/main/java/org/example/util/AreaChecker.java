package org.example.util;

public class AreaChecker {

    public static boolean checkPoint(double x, double y, double r) {
        if (x <= 0 && y >= 0) {
            return (x * x + y * y) <= (r * r);
        }

        if (x <= 0 && y <= 0) {
            return (y >= (-2*x - r));
        }

        if (x >= 0 && y <= 0) {
            return (x <= r/2) && (y >= -r);
        }

        return false;
    }
}