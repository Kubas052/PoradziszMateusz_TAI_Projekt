package controllers;

import entity.TestEntity;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;

@Named(value = "testDbController")
@ApplicationScoped
public class TestDbController {

    @PersistenceContext(unitName = "ProjektPoradziszMateuszPU")
    private EntityManager em;

    @Resource
    private UserTransaction utx;

    private String message = "Test nie wykonany";

    @PostConstruct
    public void testConnection() {
        try {
            utx.begin();
            TestEntity te = new TestEntity();
            te.setId(1L);
            te.setName("Testowa gra");
            em.merge(te);
            utx.commit();

            TestEntity found = em.find(TestEntity.class, 1L);
            if (found != null) {
                message = "SUKCES! Odczytano z bazy: " + found.getName();
            } else {
                message = "BŁĄD: Nie znaleziono rekordu.";
            }
        } catch (Exception ex) {
            message = "BŁĄD BAZY: " + ex.getMessage();
            ex.printStackTrace();
            try {
                if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) {
                    utx.rollback();
                }
            } catch (Exception ignore) {
            }
        }
    }

    public String getMessage() {
        return message;
    }
}