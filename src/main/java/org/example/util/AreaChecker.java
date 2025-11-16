package org.example.util;

public class AreaChecker {

    public static boolean checkPoint(double x, double y, double r) {
        // Проверка четверти круга (первая четверть)
        if (x >= 0 && y >= 0) {
            return (x * x + y * y) <= (r * r);
        }

        // Проверка треугольника (четвертая четверть)
        if (x >= 0 && y <= 0) {
            return (y >= (x - r));
        }

        // Проверка прямоугольника (третья четверть)
        if (x <= 0 && y <= 0) {
            return (x >= -r && y >= -r/2);
        }

        // Для второй четверти - всегда false
        return false;
    }
}
