package cl.duoc.cumbrerent.model;

import java.util.Objects;

public class Cliente {

    private static final String REGEX_RUT = "^\\d{7,8}-[\\dkK]$";
    private static final String REGEX_TELEFONO = "^\\d{9}$";

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches(REGEX_RUT)) {
            throw new IllegalArgumentException(
                    "El RUT debe ingresarse sin puntos y con guion (ejemplo: 18456789-2)."
            );
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        String telLimpio = telefono.trim();
        if (!telLimpio.matches(REGEX_TELEFONO)) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 9 dígitos numéricos."
            );
        }
        this.telefono = telLimpio;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente cliente)) return false;
        return Objects.equals(rut, cliente.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
