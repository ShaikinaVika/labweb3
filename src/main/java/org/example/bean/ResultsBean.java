package org.example.bean;

import org.example.service.PointService;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @EJB
    private PointService pointService;

    public void clearResults() {
        System.out.println("Clearing all results");
        pointService.clearResults();
    }
}