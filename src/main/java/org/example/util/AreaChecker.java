package org.example.util;

public class AreaChecker {

    public static boolean checkPoint(double x, double y, double r) {
        // Проверка четверти круга (вторая четверть - слева вверху)
        if (x <= 0 && y >= 0) {
            return (x * x + y * y) <= (r * r);
        }

        if (x <= 0 && y <= 0) {
            return (y >= (-2*x - r));
        }

        // Проверка прямоугольника (четвертая четверть - справа внизу)
        if (x >= 0 && y <= 0) {
            return (x >= 0) && (x <= r/2) && (y >= -r) && (y <= 0);
        }

        // Для второй четверти - всегда false
        return false;
    }
}