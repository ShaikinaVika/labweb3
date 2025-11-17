package org.example.bean;

import org.example.entity.PointResult;
import org.example.service.PointService;
import org.example.util.AreaChecker;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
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
        try {
            // Валидация входных данных
            if (!validateInput()) {
                return;
            }

            System.out.println("Checking point: x=" + x + ", y=" + y + ", r=" + r);
            boolean result = AreaChecker.checkPoint(x, y, r);
            PointResult pointResult = new PointResult(x, y, r, result);
            pointService.saveResult(pointResult);
            System.out.println("Result: " + result + ", saved to DB");
            getResults(); // Обновляем список результатов

            // Добавляем сообщение об успехе
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Точка проверена",
                            String.format("Точка (%.2f, %.2f) при R=%.2f - %s",
                                    x, y, r, result ? "попадает" : "не попадает")));

        } catch (Exception e) {
            // Обработка непредвиденных ошибок
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка",
                            "Произошла ошибка при проверке точки: " + e.getMessage()));
            System.err.println("Error checking point: " + e.getMessage());
        }
    }

    // Метод для обработки клика по графику
    public void handleGraphClick() {
        try {
            if (clickX == null || clickY == null || clickR == null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка",
                                "Не получены координаты клика"));
                return;
            }

            // Преобразуем координаты клика в системные координаты
            double graphX = (clickX - 150) / 100.0 * clickR;
            double graphY = (150 - clickY) / 100.0 * clickR;

            System.out.println("Graph click - pixel X:" + clickX + " Y:" + clickY +
                    " -> graph X:" + graphX + " Y:" + graphY);

            // Сохраняем предыдущие значения для валидации
            Double prevX = this.x;
            Double prevY = this.y;
            Double prevR = this.r;

            this.x = graphX;
            this.y = graphY;
            this.r = clickR;

            // Проверяем валидность преобразованных координат
            if (!validateInput()) {
                // Восстанавливаем предыдущие значения при ошибке
                this.x = prevX;
                this.y = prevY;
                this.r = prevR;
                return;
            }

            checkPoint();

        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка",
                            "Ошибка при обработке клика: " + e.getMessage()));
            System.err.println("Error handling graph click: " + e.getMessage());
        } finally {
            // Сбрасываем координаты клика
            this.clickX = null;
            this.clickY = null;
            this.clickR = null;
        }
    }

    // Метод валидации входных данных
    private boolean validateInput() {
        FacesContext context = FacesContext.getCurrentInstance();
        boolean isValid = true;

        // Валидация X
        if (x == null) {
            context.addMessage("pointForm:x",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода X",
                            "Координата X обязательна для ввода"));
            isValid = false;
        } else if (x < -4 || x > 4) {
            context.addMessage("pointForm:x",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода X",
                            "Координата X должна быть в диапазоне [-4, 4]"));
            isValid = false;
        }

        // Валидация Y
        if (y == null) {
            context.addMessage("pointForm:y",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода Y",
                            "Координата Y обязательна для ввода"));
            isValid = false;
        } else if (y < -5 || y > 3) {
            context.addMessage("pointForm:y",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода Y",
                            "Координата Y должна быть в диапазоне [-5, 3]"));
            isValid = false;
        }

        // Валидация R
        if (r == null) {
            context.addMessage("pointForm:r",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода R",
                            "Радиус R обязателен для ввода"));
            isValid = false;
        } else if (r < 1 || r > 4) {
            context.addMessage("pointForm:r",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка ввода R",
                            "Радиус R должен быть в диапазоне [1, 4]"));
            isValid = false;
        }

        return isValid;
    }

    // Поля для хранения координат клика
    private Double clickX;
    private Double clickY;
    private Double clickR;

    public Double getClickX() { return clickX; }
    public void setClickX(Double clickX) { this.clickX = clickX; }

    public Double getClickY() { return clickY; }
    public void setClickY(Double clickY) { this.clickY = clickY; }

    public Double getClickR() { return clickR; }
    public void setClickR(Double clickR) { this.clickR = clickR; }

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