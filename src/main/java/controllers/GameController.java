package controllers;

import entity.Gra;
import to.GraTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.UserTransaction;

@Named(value = "gameController")
@SessionScoped
public class GameController implements Serializable {

    @PersistenceContext(unitName = "ProjektPoradziszMateuszPU")
    private EntityManager em;

    @Resource
    private UserTransaction utx;

    private List<GraTO> graList = new ArrayList<>();

    @PostConstruct
    public void refreshData() {
        try {
            utx.begin();
            List<Gra> gry = em.createQuery("SELECT g FROM Gra g", Gra.class).getResultList();
            graList.clear();
            for (Gra g : gry) {
                graList.add(new GraTO(g.getId(), g.getTytul(), g.getPlatforma(), g.getGatunek(), g.getOcena(), g.getStatus(), false));
            }
            utx.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public List<GraTO> getGraList() {
        return graList;
    }

    public void setGraList(List<GraTO> graList) {
        this.graList = graList;
    }

    public void addRow(GraTO gra) {
        int index = graList.indexOf(gra);
        long newId = System.currentTimeMillis();
        graList.add(index + 1, new GraTO(newId, "", "", "", 0, "", true));
    }

    public void delRow(GraTO gra) {
        try {
            utx.begin();
            Gra entity = em.find(Gra.class, gra.getId());
            if (entity != null) {
                em.remove(entity);
            }
            utx.commit();
            refreshData();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public String saveData() {
        try {
            utx.begin();
            for (GraTO gto : graList) {
                if (gto.isEdited()) {
                    Gra gra = em.find(Gra.class, gto.getId());
                    if (gra == null) {
                        gra = new Gra();
                        gra.setId(gto.getId());
                    }
                    gra.setTytul(gto.getTytul());
                    gra.setPlatforma(gto.getPlatforma());
                    gra.setGatunek(gto.getGatunek());
                    gra.setOcena(gto.getOcena());
                    gra.setStatus(gto.getStatus());
                    em.merge(gra);
                }
                gto.setEdited(false);
            }
            utx.commit();
            refreshData();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "";
    }

    public String addNewGame() {
        try {
            utx.begin();
            Gra nowa = new Gra();
            nowa.setId(System.currentTimeMillis());
            nowa.setTytul("Nowa gra");
            nowa.setPlatforma("PC");
            nowa.setGatunek("Nieokreślony");
            nowa.setOcena(0);
            nowa.setStatus("Do ogrania");
            em.persist(nowa);
            utx.commit();
            refreshData();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return "";
    }
}