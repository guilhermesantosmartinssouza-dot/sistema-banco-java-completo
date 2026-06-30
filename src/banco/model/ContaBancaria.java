package banco.model;

import banco.interfaces.Operavel;

import java.time.LocalDateTime;

public abstract class ContaBancaria implements Operavel {
    private int id;
    private String numeroConta;
    private Cliente cliente;
    protected double saldo;

    protected ContaBancaria() {
    }

    protected ContaBancaria(int id, String numeroConta, Cliente cliente, double saldo) {
        this.id = id;
        this.numeroConta = numeroConta;
        this.cliente = cliente;
        this.saldo = saldo;
    }

    @Override
    public void depositar(double valor) {
        validarValorPositivo(valor);
        saldo += valor;
    }

    @Override
    public void sacar(double valor) {
        validarValorPositivo(valor);
        if (!podeSacar(valor)) {
            throw new IllegalArgumentException("Saldo insuficiente para realizar o saque.");
        }
        saldo -= valor;
    }

    @Override
    public double exibirSaldo() {
        return saldo;
    }

    public Transacao registrarTransacao(String descricao, double valor) {
        return new Transacao(0, id, getTipoConta(), descricao, valor, LocalDateTime.now());
    }

    public String gerarExtrato() {
        return "Conta " + numeroConta + " | Saldo atual: " + saldo;
    }

    protected boolean podeSacar(double valor) {
        return saldo >= valor;
    }

    protected void validarValorPositivo(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }

    public abstract String getTipoConta();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumeroConta() {
        return numeroConta;
    }

    public void setNumeroConta(String numeroConta) {
        this.numeroConta = numeroConta;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
}
