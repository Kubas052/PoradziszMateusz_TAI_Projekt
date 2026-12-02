package to;

public class GraTO {
    private Long id;
    private String tytul;
    private String platforma;
    private String gatunek;
    private Integer ocena;
    private String status;
    private boolean edited;

    public GraTO() {
    }

    public GraTO(Long id, String tytul, String platforma, String gatunek, Integer ocena, String status, boolean edited) {
        this.id = id;
        this.tytul = tytul;
        this.platforma = platforma;
        this.gatunek = gatunek;
        this.ocena = ocena;
        this.status = status;
        this.edited = edited;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTytul() { return tytul; }
    public void setTytul(String tytul) { this.tytul = tytul; }
    public String getPlatforma() { return platforma; }
    public void setPlatforma(String platforma) { this.platforma = platforma; }
    public String getGatunek() { return gatunek; }
    public void setGatunek(String gatunek) { this.gatunek = gatunek; }
    public Integer getOcena() { return ocena; }
    public void setOcena(Integer ocena) { this.ocena = ocena; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isEdited() { return edited; }
    public void setEdited(boolean edited) { this.edited = edited; }
}