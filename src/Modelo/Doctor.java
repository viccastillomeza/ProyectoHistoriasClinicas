package Modelo;

import java.io.Serializable;

public class Doctor implements Serializable {
    private static final long serialVersionUID = -2433756458774315653L;
    private long id;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCodigoId() { return "DOC-" + id; }


    private String codCmp;       // Código de Colegio Médico
    private String dni;
    private String apellidos;
    private String nombres;
    private String especialidad;
    private String turno;        // Turno de atención

    public Doctor() {
    }

    // El formulario antiguo pedía "Apellidos y nombres" en ese orden.
    private void readObject(java.io.ObjectInputStream entrada)
            throws java.io.IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        if (apellidos != null || nombres == null) return;
        String[] partes = nombres.strip().split("(?U)\\s+");
        if (partes.length == 2) {
            apellidos = partes[0];
            nombres = partes[1];
        }
        // Si hay varios cortes posibles, se conserva el texto íntegro hasta editar la ficha.
    }

    public boolean requiereSeparacion() {
        return apellidos == null;
    }

    public String getApellidos() {
        return apellidos == null ? "" : apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getNombreCompleto() {
        if (requiereSeparacion()) return getNombres();
        return (apellidos + " " + getNombres()).trim();
    }

    public Object[] Registro() {
        Object[] fila = {getCodigoId(), dni, getApellidos(), getNombres(), especialidad, turno};
        return fila;
    }

    public String getCodCmp() {
        return codCmp;
    }

    public void setCodCmp(String codCmp) {
        this.codCmp = codCmp;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres == null ? "" : nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }
}//fin clase