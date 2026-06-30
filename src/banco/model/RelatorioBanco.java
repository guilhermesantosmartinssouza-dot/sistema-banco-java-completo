package banco.model;

public class RelatorioBanco {
    private final int totalContas;
    private final double patrimonioTotal;
    private final ContaBancaria maiorSaldo;
    private final ContaBancaria menorSaldo;

    public RelatorioBanco(int totalContas, double patrimonioTotal, ContaBancaria maiorSaldo, ContaBancaria menorSaldo) {
        this.totalContas = totalContas;
        this.patrimonioTotal = patrimonioTotal;
        this.maiorSaldo = maiorSaldo;
        this.menorSaldo = menorSaldo;
    }

    public int getTotalContas() {
        return totalContas;
    }

    public double getPatrimonioTotal() {
        return patrimonioTotal;
    }

    public ContaBancaria getMaiorSaldo() {
        return maiorSaldo;
    }

    public ContaBancaria getMenorSaldo() {
        return menorSaldo;
    }
}
