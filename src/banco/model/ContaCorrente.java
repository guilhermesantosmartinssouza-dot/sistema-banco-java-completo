package banco.model;

public class ContaCorrente extends ContaBancaria {
    public static final String TIPO = "CORRENTE";

    private double limiteChequeEspecial;

    public ContaCorrente() {
    }

    public ContaCorrente(int id, String numeroConta, Cliente cliente, double saldo, double limiteChequeEspecial) {
        super(id, numeroConta, cliente, saldo);
        this.limiteChequeEspecial = limiteChequeEspecial;
    }

    public ContaCorrente(String numeroConta, Cliente cliente, double saldo, double limiteChequeEspecial) {
        this(0, numeroConta, cliente, saldo, limiteChequeEspecial);
    }

    @Override
    protected boolean podeSacar(double valor) {
        return getSaldo() + limiteChequeEspecial >= valor;
    }

    @Override
    public String getTipoConta() {
        return TIPO;
    }

    public double getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }

    public void setLimiteChequeEspecial(double limiteChequeEspecial) {
        this.limiteChequeEspecial = limiteChequeEspecial;
    }
}
