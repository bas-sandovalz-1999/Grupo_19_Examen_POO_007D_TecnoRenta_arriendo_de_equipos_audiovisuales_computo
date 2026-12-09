package cl.duoc.model;

public class EquipoAudiovisual extends Equipo implements GarantiaExtendida{

    public static final String TIPO = "Equipo Audiovisual";
    public static final double RECARGO_TRIPODE = 0.15;
    public static final String RES_HD = "HD";
    public static final String RES_FULL_HD = "Full HD";
    public static final String RES_4K = "4K";

    private String resolucion;
    private boolean incluyeTripode;
    private boolean garantiaActiva;

    public EquipoAudiovisual(String codigo, int diasArriendo, double valorBaseDiario, String resolucion, boolean incluyeTripode) {
        super(codigo, diasArriendo, valorBaseDiario);
        setResolucion(resolucion);
        this.incluyeTripode = incluyeTripode;
        this.garantiaActiva = false;
    }


    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        if (resolucion == null ||
                (!resolucion.equals(RES_HD) &&
                        !resolucion.equals(RES_FULL_HD) &&
                        !resolucion.equals(RES_4K))) {
            throw new IllegalArgumentException("Resolucion invalida, Use HD, Full HD o 4K.");
        }
        this.resolucion = resolucion;
    }

    public boolean isIncluyeTripode() {
        return incluyeTripode;
    }

    public void setIncluyeTripode(boolean incluyeTripode) {
        this.incluyeTripode = incluyeTripode;
    }

    @Override
    public double calcularCostoArriendoFinal() {
        double total = getValorBaseDiario() * getDiasArriendo();
        if (incluyeTripode) {
            total += total * RECARGO_TRIPODE;
        }
        return total;
    }

    @Override
    public boolean isGarantiaActiva() {
        return garantiaActiva;
    }

    @Override
    public void setGarantiaActiva(boolean activa) {
        this.garantiaActiva = activa;
    }
}

