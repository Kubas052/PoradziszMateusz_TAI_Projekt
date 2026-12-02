package controllers;

import java.io.Serializable;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

@Named(value = "viewFormController")
@ViewScoped
public class ViewFormController implements Serializable {

    private String selectedGame = "";

    public String getSelectedGame() {
        return selectedGame;
    }

    public void setSelectedGame(String selectedGame) {
        this.selectedGame = selectedGame;
    }
}