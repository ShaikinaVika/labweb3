package org.example.service;

import org.example.entity.PointResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import java.util.List;

@Stateless
public class PointService {

    @PersistenceContext
    private EntityManager entityManager;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void saveResult(PointResult result) {
        entityManager.persist(result);
    }

    public List<PointResult> getAllResults() {
        return entityManager.createNamedQuery("PointResult.findAll", PointResult.class)
                .getResultList();
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void clearResults() {
        entityManager.createQuery("DELETE FROM PointResult").executeUpdate();
    }
}