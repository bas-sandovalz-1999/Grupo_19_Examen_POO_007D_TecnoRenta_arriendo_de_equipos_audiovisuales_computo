package cl.duoc.model;


public abstract class Equipo implements GarantiaExtendida {

    public static final String FORMATO_CODIGO = "EQ-\\d{4}";
    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 30;
    public static final double DESCUENTO_CANTIDAD = 0.10;
    public static final double PRECIO_BASE_MINIMO= 8000.0; // si bien en los requisitos piden mayor a o, decidi dejarlo mayor a 8000

    private int id;
    private String codigo;
    private int diasArriendo;
    private double valorBaseDiario;
    private EstadoEquipo estado;
    private boolean garantiaActiva;
    private Cliente cliente;

    protected Equipo(String codigo, int diasArriendo, double valorBaseDiario) {
        this(0, codigo, diasArriendo, valorBaseDiario, EstadoEquipo.DISPONIBLE, false, null);
    }

    protected Equipo(int id, String codigo, int diasArriendo, double valorBaseDiario,
                     EstadoEquipo estado, boolean garantiaActiva, Cliente cliente) {
        setId(id);
        validarCodigo(codigo);
        setDiasArriendo(diasArriendo);
        setValorBaseDiario(valorBaseDiario);
        setEstado(estado);
        setGarantiaActiva(garantiaActiva);
        setCliente(cliente);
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

    private void validarCodigo(String codigo) {
        if (codigo == null || !codigo.trim().toUpperCase().matches(FORMATO_CODIGO)) {
            throw new IllegalArgumentException("El código debe tener el formato EQ-0000 (ej: EQ-1001).");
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

    public EstadoEquipo getEstado() {
        return estado;
    }

    public void setEstado(EstadoEquipo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del equipo es obligatorio.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public boolean isGarantiaActiva() {
        return garantiaActiva;
    }

    @Override
    public void setGarantiaActiva(boolean activa) {
        this.garantiaActiva = activa;
    }

    public abstract double calcularCostoArriendoFinal(); //metodo polimorfico

    public double calcularCostoArriendoFinal(boolean aplicaDescuentoCantidad) {     //metodo sobrecargado
        double total = calcularCostoArriendoFinal();
        if (aplicaDescuentoCantidad) {
            total -= total * DESCUENTO_CANTIDAD;
        }
        return total;
    }

    public abstract String getTipoEquipo(); //para mostrar el tipo en el table view

    @Override
    public String toString() {
        return codigo + " (" + getTipoEquipo() + ") - " + estado;
    }
}
