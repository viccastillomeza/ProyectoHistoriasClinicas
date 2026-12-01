package Modelo;

import java.io.Serializable;

public class HistoriaClinica implements Serializable {

    private static final long serialVersionUID = -5257144043042507602L;
    private String numHistoria; // ID permanente; también conserva los números de archivos anteriores.
    private String dniPaciente;
    private String nombrePaciente;
    private String apellidosPaciente; // En archivos anteriores nombrePaciente contenía el nombre completo.
    private String especialidad;
    private String doctor;
    private String fecha;           // Formato dd/MM/yyyy (necesario para RF-08 y RF-09)
    private String prioridad;       // 1-EMERGENCIA, 2-URGENCIA, 3-CONSULTA EXTERNA
    private String diagnostico;     // Detalle de la atención médica
    private String tratamiento;     // Receta o indicaciones

    public HistoriaClinica() {
    }

    // Devuelve los datos formateados como fila para el JTable
    public Object[] Registro(int num) {
        Object[] fila = {
            num, numHistoria, dniPaciente, getNombrePaciente(),
            especialidad, doctor, fecha, prioridad, diagnostico, tratamiento
        };
        return fila;
    }

    // Getters y Setters
    public String getNumHistoria() { return numHistoria; }
    public void setNumHistoria(String numHistoria) { this.numHistoria = numHistoria; }

    public String getDniPaciente() { return dniPaciente; }
    public void setDniPaciente(String dniPaciente) { this.dniPaciente = dniPaciente; }

    public String getNombrePaciente() {
        return (getApellidosPaciente() + " " + getNombresPaciente()).trim();
    }

    // Admite fuentes antiguas que solo conocen el nombre completo.
    public void setNombrePaciente(String completo) {
        apellidosPaciente = null;
        nombrePaciente = completo;
    }

    public String getApellidosPaciente() { return apellidosPaciente == null ? "" : apellidosPaciente; }
    public String getNombresPaciente() { return nombrePaciente == null ? "" : nombrePaciente; }

    public void setDatosPaciente(String apellidos, String nombres) {
        apellidosPaciente = apellidos;
        nombrePaciente = nombres;
    }

    public boolean tieneNombreAnterior() { return apellidosPaciente == null; }

    public Object[] filaAtencion() {
        return new Object[]{numHistoria, dniPaciente, getApellidosPaciente(), getNombresPaciente(),
                especialidad, doctor, fecha, prioridad, diagnostico, tratamiento};
    }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getDoctor() { return doctor; }
    public void setDoctor(String doctor) { this.doctor = doctor; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(String tratamiento) { this.tratamiento = tratamiento; }
}//fin de la clase