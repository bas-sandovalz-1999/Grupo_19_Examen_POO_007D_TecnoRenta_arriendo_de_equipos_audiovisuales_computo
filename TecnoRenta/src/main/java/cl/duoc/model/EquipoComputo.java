package cl.duoc.model;

public class EquipoComputo extends Equipo{

    public static final int MIN_RAM=8;
    public static final int MAX_RAM=128;
    public static final double RECARGO_RAM=0.25;
    public static final int UMBRAL_RECARGO_RAM = 32;
    public static final String TIPO = "Equipo de Cómputo";

    private int memoriaRamGb;
    private boolean tarjetaDedicada;

    public EquipoComputo(String codigo, int diasArriendo, double valorBaseDiario, int memoriaRamGb, boolean tarjetaDedicada) {
        super(codigo, diasArriendo, valorBaseDiario);
        setMemoriaRamGb(memoriaRamGb);
        setTarjetaDedicada(tarjetaDedicada);
    }

    public EquipoComputo(int id, String codigo, int diasArriendo, double valorBaseDiario, EstadoEquipo estado, boolean garantiaActiva, Cliente cliente,
                         int memoriaRamGb, boolean tarjetaDedicada) {
        super(id, codigo, diasArriendo, valorBaseDiario, estado, garantiaActiva, cliente);
        setMemoriaRamGb(memoriaRamGb);
        setTarjetaDedicada(tarjetaDedicada);
    }

    public int getMemoriaRamGb() {
        return memoriaRamGb;
    }

    public void setMemoriaRamGb(int memoriaRamGb) {
        if (memoriaRamGb < MIN_RAM || memoriaRamGb > MAX_RAM) {
            throw new IllegalArgumentException("Debes ingresar entre 8 a 128 GB de ram");
        }
        this.memoriaRamGb = memoriaRamGb;
    }

    public boolean isTarjetaDedicada() {
        return tarjetaDedicada;
    }

    public void setTarjetaDedicada(boolean tarjetaDedicada) {
        this.tarjetaDedicada = tarjetaDedicada;
    }

    @Override
    public double calcularCostoArriendoFinal() {
        double total = getValorBaseDiario() * getDiasArriendo();
        if (memoriaRamGb >= UMBRAL_RECARGO_RAM) {
            total += total * RECARGO_RAM;
        }
        return total;
    }

    @Override
    public String getTipoEquipo() {
        return TIPO;
    }

}
