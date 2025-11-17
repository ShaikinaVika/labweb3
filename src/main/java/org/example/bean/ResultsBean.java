package org.example.bean;

import org.example.service.PointService;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @EJB
    private PointService pointService;

    public void clearResults() {
        try {
            System.out.println("Clearing all results");
            pointService.clearResults();

            // Сообщение об успешном удалении
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Успех",
                            "Все результаты очищены"));

        } catch (Exception e) {
            // Обработка ошибок при очистке
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка",
                            "Не удалось очистить результаты: " + e.getMessage()));
            System.err.println("Error clearing results: " + e.getMessage());
        }
    }
}