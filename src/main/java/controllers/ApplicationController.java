package controllers;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@Named(value = "applicationController")
@ApplicationScoped
public class ApplicationController {

    private String appName = "GameShelf";

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }
}