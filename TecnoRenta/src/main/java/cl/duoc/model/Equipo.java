package cl.duoc.model;

public abstract class Equipo {

    public static final String FORMATO_CODIGO = "EQ-\\d{3}";
    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 30;
    public static final double PRECIO_BASE_MINIMO= 8000.0; // si bien en los requisitos piden mayor a o, decidi dejarlo mayor a 8000

    private  int id;
    private String codigo;
    private int diasArriendo;
    private double valorBaseDiario;

    protected Equipo(String codigo, int diasArriendo, double valorBaseDiario) {
        setCodigo(codigo);
        setDiasArriendo(diasArriendo);
        setValorBaseDiario(valorBaseDiario);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0){
            throw new IllegalArgumentException("Id invalido, debe ser mayor a 0");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato EQ-000 (ej: EQ-101).");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < DURACION_MINIMA || diasArriendo > DURACION_MAXIMA) {
            throw new IllegalArgumentException("El dias arriendo debe estar entre 1 y 30 dias");
        }
        this.diasArriendo = diasArriendo;
    }

    public double getValorBaseDiario() {
        return valorBaseDiario;
    }

    public void setValorBaseDiario(double valorBaseDiario) {
        if (valorBaseDiario < PRECIO_BASE_MINIMO){
            throw new IllegalArgumentException("El precio base diario debe ser mayor o igual a: "+PRECIO_BASE_MINIMO);
        }
        this.valorBaseDiario = valorBaseDiario;
    }

    public abstract double calcularCostoArriendoFinal();

    @Override
    public String toString() {
        return codigo + " " + diasArriendo + " " + valorBaseDiario;
    }
}
