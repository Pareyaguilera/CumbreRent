package cl.duoc.cumbrerent.model;

import java.util.List;

public class Carpa extends EquipoOutdoor {

    public static final List<String> TEMPORADAS_VALIDAS = List.of(
            "Verano", "3 estaciones", "4 estaciones"
    );

    private int capacidadPersonas;
    private String temporada;

    // Constructor para carpa nueva (estado inicial "Reservado")
    public Carpa(String codigo, String marca, String modelo, double pesoKg,
                 int diasArriendo, Cliente cliente, int capacidadPersonas, String temporada) {
        this(codigo, marca, modelo, pesoKg, diasArriendo, "Reservado", cliente,
                capacidadPersonas, temporada);
    }

    // Constructor completo (para cargar desde MySQL con su estado actual)
    public Carpa(String codigo, String marca, String modelo, double pesoKg,
                 int diasArriendo, String estado, Cliente cliente,
                 int capacidadPersonas, String temporada) {
        super(codigo, marca, modelo, pesoKg, diasArriendo, estado, cliente);
        if (!getCodigo().startsWith("CRP-")) {
            throw new IllegalArgumentException(
                    "El código de una carpa debe comenzar con 'CRP-' (ejemplo: CRP-0104)."
            );
        }
        setCapacidadPersonas(capacidadPersonas);
        setTemporada(temporada);
    }

    @Override
    public String getTipo() {
        return "Carpa";
    }

    @Override
    public int calcularCostoBase() {
        int tarifaDiaria = 8000 + (capacidadPersonas * 2000);
        if ("4 estaciones".equals(temporada)) {
            tarifaDiaria += 3000;
        }
        return tarifaDiaria * getDiasArriendo();
    }

    public int getCapacidadPersonas() {
        return capacidadPersonas;
    }

    public void setCapacidadPersonas(int capacidadPersonas) {
        if (capacidadPersonas < 1 || capacidadPersonas > 8) {
            throw new IllegalArgumentException(
                    "La capacidad de la carpa debe estar entre 1 y 8 personas."
            );
        }
        this.capacidadPersonas = capacidadPersonas;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        if (temporada == null || !TEMPORADAS_VALIDAS.contains(temporada)) {
            throw new IllegalArgumentException(
                    "Temporada inválida. Debe ser una de: " + TEMPORADAS_VALIDAS
            );
        }
        this.temporada = temporada;
    }
}