package Modelo;

import java.io.Serializable;

public class Especialidad implements Serializable {

    private static final long serialVersionUID = 8638767636127074750L;
    private long id;
    private String cod; // Código histórico de versiones anteriores.

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCodigoId() { return "ESP-" + id; }

    private String nom;
    private String consultorio;
    private double costo;

    public static Especialidad inicial(String nombre, String consultorio, double costo) {
        Especialidad especialidad = new Especialidad();
        especialidad.setNom(nombre);
        especialidad.setConsultorio(consultorio);
        especialidad.setCosto(costo);
        return especialidad;
    }

    public static String claveNombre(String nombre) {
        if (nombre == null) return "";
        return java.text.Normalizer.normalize(nombre, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("(?U)\\s+", " ").trim()
                .toLowerCase(java.util.Locale.ROOT);
    }

    public Especialidad() {
    }

    // Método para agregar una fila al JTable (igual que en Proyecto04)
    public Object[] Registro() {
        Object[] fila = {getCodigoId(), nom, consultorio, costo};
        return fila;
    }

    // Getters y Setters
    public String getCod() {
        return cod;
    }

    public void setCod(String cod) {
        this.cod = cod;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getConsultorio() {
        return consultorio;
    }

    public void setConsultorio(String consultorio) {
        this.consultorio = consultorio;
    }

    public double getCosto() {
        return costo;
    }

    public void setCosto(double costo) {
        this.costo = costo;
    }
}//fin clase