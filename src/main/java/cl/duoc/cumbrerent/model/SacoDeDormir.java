package cl.duoc.cumbrerent.model;

import java.util.List;

public class SacoDeDormir extends EquipoOutdoor {

    public static final List<String> RELLENOS_VALIDOS = List.of(
            "Sintético", "Pluma"
    );

    private int tempMinimaC;
    private String tipoRelleno;

    // Constructor para saco nuevo (estado inicial "Reservado")
    public SacoDeDormir(String codigo, String marca, String modelo, double pesoKg,
                        int diasArriendo, Cliente cliente, int tempMinimaC, String tipoRelleno) {
        this(codigo, marca, modelo, pesoKg, diasArriendo, "Reservado", cliente,
                tempMinimaC, tipoRelleno);
    }

    // Constructor completo (para cargar desde MySQL con su estado actual)
    public SacoDeDormir(String codigo, String marca, String modelo, double pesoKg,
                        int diasArriendo, String estado, Cliente cliente,
                        int tempMinimaC, String tipoRelleno) {
        super(codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente);
        if (!getCodigo().startsWith("SAC-")) {
            throw new IllegalArgumentException(
                    "El código de un saco de dormir debe comenzar con 'SAC-' (ejemplo: SAC-0215)."
            );
        }
        setTempMinimaC(tempMinimaC);
        setTipoRelleno(tipoRelleno);
    }

    @Override
    public String getTipo() {
        return "Saco de dormir";
    }

    @Override
    public int calcularCostoBase() {
        int tarifaDiaria = 5000;
        if ("Pluma".equals(tipoRelleno)) {
            tarifaDiaria += 2500;
        }
        if (tempMinimaC < 0) {
            tarifaDiaria += 1500;
        }
        return tarifaDiaria * getDiasArriendo();
    }

    public int getTempMinimaC() {
        return tempMinimaC;
    }

    public void setTempMinimaC(int tempMinimaC) {
        if (tempMinimaC < -20 || tempMinimaC > 15) {
            throw new IllegalArgumentException(
                    "La temperatura mínima debe estar entre -20 y 15 °C."
            );
        }
        this.tempMinimaC = tempMinimaC;
    }

    public String getTipoRelleno() {
        return tipoRelleno;
    }

    public void setTipoRelleno(String tipoRelleno) {
        if (tipoRelleno == null || !RELLENOS_VALIDOS.contains(tipoRelleno)) {
            throw new IllegalArgumentException(
                    "Tipo de relleno inválido. Debe ser uno de: " + RELLENOS_VALIDOS
            );
        }
        this.tipoRelleno = tipoRelleno;
    }
}