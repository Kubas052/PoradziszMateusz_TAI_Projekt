package controllers;

import entity.Uzytkownik;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.enterprise.context.SessionScoped;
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

    private String loggedUser = "Gość";
    private String loginInput;
    private String passwordInput;
    private String errorMessage = "";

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
            }
            utx.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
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
        loggedUser = "Gość";
        loginInput = null;
        passwordInput = null;
        return "logonWindow?faces-redirect=true";
    }

    public String getLoggedUser() { return loggedUser; }
    public void setLoggedUser(String loggedUser) { this.loggedUser = loggedUser; }
    public String getLoginInput() { return loginInput; }
    public void setLoginInput(String loginInput) { this.loginInput = loginInput; }
    public String getPasswordInput() { return passwordInput; }
    public void setPasswordInput(String passwordInput) { this.passwordInput = passwordInput; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}