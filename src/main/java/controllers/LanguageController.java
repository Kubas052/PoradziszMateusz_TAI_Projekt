package controllers;

import java.io.Serializable;
import java.util.Locale;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;

@Named(value = "languageController")
@SessionScoped
public class LanguageController implements Serializable {

    private Locale locale = new Locale("pl");

    public String setPolish() {
        locale = new Locale("pl");
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
        return "";
    }

    public String setEnglish() {
        locale = Locale.ENGLISH;
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
        return "";
    }

    public Locale getLocale() {
        return locale;
    }
}