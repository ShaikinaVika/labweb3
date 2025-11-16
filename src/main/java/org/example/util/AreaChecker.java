package org.example.util;

public class AreaChecker {

    public static boolean checkPoint(double x, double y, double r) {
        // Проверка четверти круга (первая четверть)
        if (x >= 0 && y >= 0) {
            return (x * x + y * y) <= (r * r);
        }

        // Проверка треугольника (четвертая четверть)
        if (x >= 0 && y <= 0) {
            return (y >= (x - r)) && (x >= 0) && (y >= -r);
        }

        // Проверка прямоугольника (третья четверть)
        if (x <= 0 && y <= 0) {
            return (x >= -r) && (x <= 0) && (y >= -r/2) && (y <= 0);
        }

        // Для второй четверти - всегда false
        return false;
    }
}