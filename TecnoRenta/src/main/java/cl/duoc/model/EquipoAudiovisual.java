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
        return 0;
    }

    @Override
    public boolean isGarantiaActiva() {
        return false;
    }

    @Override
    public void setGarantiaActiva(boolean activa) {

    }
}
