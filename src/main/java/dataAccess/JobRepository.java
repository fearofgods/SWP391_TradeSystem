package dataAccess;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import models.JobEntity;
import models.OrderEntity;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

public class JobRepository{
    private final EntityManager entityManager;

    public JobRepository() {
        entityManager = DbFactory.getFactory().createEntityManager();
    }


    public JobRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public boolean add(JobEntity entity) {
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(entity);
            transaction.commit();

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            transaction.rollback();
        }

        return false;
    }
    public boolean getJobToday(){
        LocalDateTime currentDate = LocalDateTime.now();
        LocalDateTime startDay = LocalDateTime.of(
                currentDate.getYear(),
                currentDate.getMonth(),
                currentDate.getDayOfMonth(),
                0,
                0,
                0
        );

        LocalDateTime endDay = LocalDateTime.of(
                currentDate.getYear(),
                currentDate.getMonth(),
                currentDate.getDayOfMonth(),
                23,
                59,
                59
        );
        try {
            JobEntity jobEntity = entityManager
                    .createQuery("SELECT j FROM job j WHERE j.createAt >= :startDay AND j.createAt <= :endDay", JobEntity.class)
                    .setParameter("startDay", startDay)
                    .setParameter("endDay", endDay)
                    .getSingleResult();
            return jobEntity != null;
        }catch (Exception e){
            return false;
        }
    }

}
