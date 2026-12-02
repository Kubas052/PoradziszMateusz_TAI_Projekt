package controllers;

import entity.Uzytkownik;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;

@Named(value = "sessionController")
@SessionScoped
public class SessionController implements Serializable {

    @PersistenceContext(unitName = "ProjektPoradziszMateuszPU")
    private EntityManager em;

    @Resource
    private UserTransaction utx;

    @Inject
    private ApplicationController applicationController;

    private String loggedUser = "Gość";
    private String role = "GUEST";
    private String loginInput;
    private String passwordInput;
    private String errorMessage = "";
    private Long loggedUserId = 0L;

    @PostConstruct
    public void init() {
        try {
            utx.begin();
            Long count = em.createQuery("SELECT COUNT(u) FROM Uzytkownik u", Long.class).getSingleResult();
            if (count == 0) {
                Uzytkownik admin = new Uzytkownik();
                admin.setId(1L);
                admin.setLogin("admin");
                admin.setHaslo("admin123");
                admin.setRola("ADMIN");
                em.persist(admin);

                Uzytkownik user = new Uzytkownik();
                user.setId(2L);
                user.setLogin("user");
                user.setHaslo("user");
                user.setRola("USER");
                em.persist(user);

                Uzytkownik user2 = new Uzytkownik();
                user2.setId(3L);
                user2.setLogin("user2");
                user2.setHaslo("user2");
                user2.setRola("USER");
                em.persist(user2);
            }
            utx.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) utx.rollback(); } catch (Exception ignore) {}
        }
    }

    public String login() {
        try {
            utx.begin();
            List<Uzytkownik> users = em.createQuery("SELECT u FROM Uzytkownik u WHERE u.login = :login AND u.haslo = :haslo", Uzytkownik.class)
                    .setParameter("login", loginInput)
                    .setParameter("haslo", passwordInput)
                    .getResultList();
            utx.commit();

            if (!users.isEmpty()) {
                loggedUser = users.get(0).getLogin();
                role = users.get(0).getRola();
                loggedUserId = users.get(0).getId();
                errorMessage = "";
                return "index?faces-redirect=true";
            } else {
                errorMessage = "Błędny login lub hasło!";
                return "";
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            errorMessage = "Błąd bazy: " + ex.getMessage();
            return "";
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "logonWindow?faces-redirect=true";
    }

    public String getSessionId() {
        return FacesContext.getCurrentInstance().getExternalContext().getSessionId(false);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public String getAppNameFromAppController() {
        return applicationController.getAppName();
    }

    public String getLoggedUser() { return loggedUser; }
    public void setLoggedUser(String loggedUser) { this.loggedUser = loggedUser; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getLoginInput() { return loginInput; }
    public void setLoginInput(String loginInput) { this.loginInput = loginInput; }
    public String getPasswordInput() { return passwordInput; }
    public void setPasswordInput(String passwordInput) { this.passwordInput = passwordInput; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Long getLoggedUserId() { return loggedUserId; }
    public void setLoggedUserId(Long loggedUserId) { this.loggedUserId = loggedUserId; }
}