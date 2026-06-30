package banco.model;

public class ContaPoupanca extends ContaBancaria {
    public static final String TIPO = "POUPANCA";

    private double taxaRendimento;

    public ContaPoupanca() {
    }

    public ContaPoupanca(int id, String numeroConta, Cliente cliente, double saldo, double taxaRendimento) {
        super(id, numeroConta, cliente, saldo);
        this.taxaRendimento = taxaRendimento;
    }

    public ContaPoupanca(String numeroConta, Cliente cliente, double saldo, double taxaRendimento) {
        this(0, numeroConta, cliente, saldo, taxaRendimento);
    }

    public double calcularRendimento() {
        return getSaldo() * (taxaRendimento / 100.0);
    }

    public double aplicarRendimento() {
        double rendimento = calcularRendimento();
        if (rendimento > 0) {
            depositar(rendimento);
        }
        return rendimento;
    }

    @Override
    public String getTipoConta() {
        return TIPO;
    }

    public double getTaxaRendimento() {
        return taxaRendimento;
    }

    public void setTaxaRendimento(double taxaRendimento) {
        this.taxaRendimento = taxaRendimento;
    }
}
