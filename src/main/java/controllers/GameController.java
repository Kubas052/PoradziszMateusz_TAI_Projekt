package controllers;

import entity.Gra;
import to.GraTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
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

    @Inject
    private SessionController sessionController;

    private List<GraTO> graList = new ArrayList<>();
    private String sortColumn = "tytul";

    @PostConstruct
    public void refreshData() {
        try {
            utx.begin();
            List<Gra> gry = em.createQuery("SELECT g FROM Gra g WHERE g.userId = :uid", Gra.class)
                    .setParameter("uid", sessionController.getLoggedUserId())
                    .getResultList();
            graList.clear();
            for (Gra g : gry) {
                graList.add(new GraTO(g.getId(), g.getTytul(), g.getPlatforma(), g.getGatunek(), g.getOcena(), g.getStatus(), false));
            }
            utx.commit();
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) utx.rollback(); } catch (Exception ignore) {}
        }
    }

    public List<GraTO> getGraList() { return graList; }
    public void setGraList(List<GraTO> graList) { this.graList = graList; }

    public void sort(String column) {
        this.sortColumn = column;
        Collections.sort(graList, new Comparator<GraTO>() {
            @Override
            public int compare(GraTO a, GraTO b) {
                int result = 0;
                if ("tytul".equals(sortColumn)) result = a.getTytul().compareTo(b.getTytul());
                else if ("platforma".equals(sortColumn)) result = a.getPlatforma().compareTo(b.getPlatforma());
                else if ("gatunek".equals(sortColumn)) result = a.getGatunek().compareTo(b.getGatunek());
                else if ("ocena".equals(sortColumn)) result = a.getOcena().compareTo(b.getOcena());
                else if ("status".equals(sortColumn)) result = a.getStatus().compareTo(b.getStatus());
                return result;
            }
        });
    }

    public void editRow(GraTO gra) { gra.setEdited(true); }

    public void addRow(GraTO gra) {
        if (!sessionController.isAdmin()) return;
        int index = graList.indexOf(gra);
        long newId = System.currentTimeMillis();
        graList.add(index + 1, new GraTO(newId, "", "", "", 0, "", true));
    }

    public void delRow(GraTO gra) {
        if (!sessionController.isAdmin()) return;
        try {
            utx.begin();
            Gra entity = em.find(Gra.class, gra.getId());
            if (entity != null) em.remove(entity);
            utx.commit();
            refreshData();
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) utx.rollback(); } catch (Exception ignore) {}
        }
    }

    public String saveData() {
        if (!sessionController.isAdmin()) return "";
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
                    gra.setUserId(sessionController.getLoggedUserId());
                    em.merge(gra);
                }
                gto.setEdited(false);
            }
            utx.commit();
            refreshData();
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) utx.rollback(); } catch (Exception ignore) {}
        }
        return "";
    }

    public String addNewGame() {
        if (!sessionController.isAdmin()) return "";
        try {
            utx.begin();
            Gra nowa = new Gra();
            long newId = System.currentTimeMillis();
            nowa.setId(newId);
            nowa.setTytul("Nowa gra");
            nowa.setPlatforma("PC");
            nowa.setGatunek("Akcja");
            nowa.setOcena(0);
            nowa.setStatus("Do ogrania");
            nowa.setUserId(sessionController.getLoggedUserId());
            em.persist(nowa);
            utx.commit();
            refreshData();
            for (GraTO gto : graList) {
                if (gto.getId().equals(newId)) {
                    gto.setEdited(true);
                    break;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            try { if (utx.getStatus() == javax.transaction.Status.STATUS_ACTIVE) utx.rollback(); } catch (Exception ignore) {}
        }
        return "";
    }

    public long getTotalGames() { return graList.size(); }
    public long getFinishedGames() {
        long count = 0;
        for (GraTO g : graList) if ("Ukończona".equals(g.getStatus())) count++;
        return count;
    }

    public String getSortColumn() { return sortColumn; }
    public void setSortColumn(String sortColumn) { this.sortColumn = sortColumn; }
}