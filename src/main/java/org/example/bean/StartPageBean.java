package org.example.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Named
@RequestScoped
public class StartPageBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String currentTime;

    public StartPageBean() {
        updateTime();
    }

    public void updateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        this.currentTime = LocalDateTime.now().format(formatter);
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public String getStudentInfo() {
        return "Шайкина Виктория Евгеньевна, Группа: P3216, Вариант: 321611";
    }
}
