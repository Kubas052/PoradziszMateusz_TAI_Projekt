package entity;

import java.io.Serializable;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "t_uzytkownicy")
public class Uzytkownik implements Serializable {
    @Id
    private Long id;
    private String login;
    private String haslo;
    private String rola;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getHaslo() { return haslo; }
    public void setHaslo(String haslo) { this.haslo = haslo; }
    public String getRola() { return rola; }
    public void setRola(String rola) { this.rola = rola; }
}