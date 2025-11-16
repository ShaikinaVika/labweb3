package org.example.bean;

import org.example.entity.PointResult;
import org.example.service.PointService;
import org.example.util.AreaChecker;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class PointBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Double x = -4.0;
    private Double y = 0.0;
    private Double r = 1.0;

    @EJB
    private PointService pointService;

    public void checkPoint() {
        System.out.println("Checking point: x=" + x + ", y=" + y + ", r=" + r);
        boolean result = AreaChecker.checkPoint(x, y, r);
        PointResult pointResult = new PointResult(x, y, r, result);
        pointService.saveResult(pointResult);
        System.out.println("Result: " + result + ", saved to DB");
        getResults();
    }

    // Метод для обработки клика по графику
    public void handleGraphClick() {
        // Преобразуем координаты клика в системные координаты
        // Предполагаем, что график 300x300 пикселей, центр в (150,150)
        // Масштаб: 100 пикселей = 1 единица
        double graphX = (this.clickX - 150) / 100.0 * r;
        double graphY = (150 - this.clickY) / 100.0 * r;

        this.x = graphX;
        this.y = graphY;
        checkPoint();
    }

    // Поля для хранения координат клика
    private Double clickX;
    private Double clickY;

    public Double getClickX() { return clickX; }
    public void setClickX(Double clickX) { this.clickX = clickX; }

    public Double getClickY() { return clickY; }
    public void setClickY(Double clickY) { this.clickY = clickY; }

    public List<PointResult> getResults() {
        List<PointResult> results = pointService.getAllResults();
        System.out.println("Retrieved " + results.size() + " results from DB");
        return results;
    }

    // Геттеры и сеттеры
    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }

    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }

    public Double getR() { return r; }
    public void setR(Double r) { this.r = r; }
}