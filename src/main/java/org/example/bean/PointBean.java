package org.example.bean;

import org.example.entity.PointResult;
import org.example.service.PointService;
import org.example.util.AreaChecker;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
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

    @Inject
    private PointService pointService;

    public void checkPoint() {
        boolean result = AreaChecker.checkPoint(x, y, r);
        PointResult pointResult = new PointResult(x, y, r, result);
        pointService.saveResult(pointResult);
    }

    public void handleCanvasClick(double clickX, double clickY) {
        // Преобразование координат клика в системные координаты
        double scaledX = (clickX - 150) / 100 * r;
        double scaledY = (150 - clickY) / 100 * r;

        this.x = scaledX;
        this.y = scaledY;
        checkPoint();
    }

    public List<PointResult> getResults() {
        return pointService.getAllResults();
    }

    // Геттеры и сеттеры
    public Double getX() { return x; }
    public void setX(Double x) { this.x = x; }

    public Double getY() { return y; }
    public void setY(Double y) { this.y = y; }

    public Double getR() { return r; }
    public void setR(Double r) { this.r = r; }
}
