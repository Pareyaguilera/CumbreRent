package cl.duoc.cumbrerent.model;

import java.util.List;

public abstract class EquipoOutdoor implements Arrendable {

    public static final List<String> ESTADOS_VALIDOS = List.of(
            "Reservado", "Entregado", "En revisión", "Devuelto"
    );

    private static final String REGEX_CODIGO = "^(CRP|SAC)-\\d{4}$";

    private final String codigo; // final: no se puede modificar una vez registrado (C5)
    private String marca;
    private String modelo;
    private double pesoKg;
    private int diasArriendo;
    private String estado;
    private Cliente cliente;

    // Constructor para registrar un equipo nuevo (parte en "Reservado")
    public EquipoOutdoor(String codigo, String marca, String modelo,
                         double pesoKg, int diasArriendo, Cliente cliente) {
        this(codigo, marca, modelo, pesoKg, diasArriendo, "Reservado", cliente);
    }

    // Constructor sobrecargado (útil al cargar desde la BD con su estado actual)
    public EquipoOutdoor(String codigo, String marca, String modelo,
                         double pesoKg, int diasArriendo, String estado, Cliente cliente) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del equipo es obligatorio.");
        }
        String codigoLimpio = codigo.trim().toUpperCase();
        if (!codigoLimpio.matches(REGEX_CODIGO)) {
            throw new IllegalArgumentException(
                    "El código debe tener formato CRP-0000 o SAC-0000 (ejemplo: CRP-0104)."
            );
        }
        this.codigo = codigoLimpio;
        setMarca(marca);
        setModelo(modelo);
        setPesoKg(pesoKg);
        setDiasArriendo(diasArriendo);
        setEstado(estado);
        setCliente(cliente);
    }

    // Métodos abstractos (polimorfismo en Carpa y SacoDeDormir)
    public abstract String getTipo();
    public abstract int calcularCostoBase();

    // Sobrecarga de método: sin descuento vs. con evaluación de regla R4 (3 o más equipos)
    public int calcularCostoFinal() {
        return calcularCostoBase();
    }

    public int calcularCostoFinal(int cantidadEquiposCliente) {
        int base = calcularCostoBase();
        if (cantidadEquiposCliente >= 3) {
            return (int) Math.round(base * 0.90);
        }
        return base;
    }

    // Implementación de la interfaz Arrendable
    @Override
    public int calcularGarantia() {
        return (int) Math.round(calcularCostoBase() * 0.25);
    }

    @Override
    public boolean estaListoParaEntrega() {
        return "Reservado".equals(this.estado);
    }

    // Getters y Setters con validaciones (C7)
    public String getCodigo() {
        return codigo;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del equipo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del equipo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < 0.2 || pesoKg > 25.0) {
            throw new IllegalArgumentException("El peso debe estar entre 0,2 y 25,0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < 1 || diasArriendo > 30) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 30.");
        }
        this.diasArriendo = diasArriendo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException(
                    "Estado inválido. Debe ser uno de: " + ESTADOS_VALIDOS
            );
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente al equipo.");
        }
        this.cliente = cliente;
    }
}
