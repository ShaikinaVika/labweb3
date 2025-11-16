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

    private Double x = 0.0;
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

        // Принудительно обновляем список результатов
        // Это нужно для корректного отображения в AJAX
        getResults();
    }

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