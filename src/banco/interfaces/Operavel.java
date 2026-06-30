package banco.interfaces;

public interface Operavel {
    void depositar(double valor);

    void sacar(double valor);

    double exibirSaldo();
}
