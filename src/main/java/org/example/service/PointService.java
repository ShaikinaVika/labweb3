package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.example.entity.PointResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class PointService {

    @PersistenceContext
    private EntityManager entityManager;

    public void saveResult(PointResult result) {
        entityManager.persist(result);
    }

    public List<PointResult> getAllResults() {
        return entityManager.createNamedQuery("PointResult.findAll", PointResult.class)
                .getResultList();
    }

    public void clearResults() {
        entityManager.createQuery("DELETE FROM PointResult").executeUpdate();
    }
}
