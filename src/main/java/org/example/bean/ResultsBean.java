package org.example.bean;

import org.example.service.PointService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class ResultsBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private PointService pointService;

    public void clearResults() {
        pointService.clearResults();
    }
}