package banco.service;

import banco.dao.ClienteDAO;
import banco.dao.ContaCorrenteDAO;
import banco.dao.ContaPoupancaDAO;
import banco.dao.TransacaoDAO;
import banco.model.Cliente;
import banco.model.ContaBancaria;
import banco.model.ContaCorrente;
import banco.model.ContaPoupanca;
import banco.model.RelatorioBanco;
import banco.model.Transacao;
import banco.util.ValidacaoUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class BancoService {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ContaCorrenteDAO contaCorrenteDAO = new ContaCorrenteDAO();
    private final ContaPoupancaDAO contaPoupancaDAO = new ContaPoupancaDAO();
    private final TransacaoDAO transacaoDAO = new TransacaoDAO();

    public Cliente cadastrarCliente(String nome, String cpf, String telefone) {
        validarCliente(nome, cpf, telefone, 0);
        Cliente cliente = new Cliente(nome.trim(), ValidacaoUtil.somenteDigitos(cpf), telefone.trim());
        return clienteDAO.salvar(cliente);
    }

    public void atualizarCliente(int id, String nome, String cpf, String telefone) {
        validarCliente(nome, cpf, telefone, id);
        Cliente cliente = new Cliente(id, nome.trim(), ValidacaoUtil.somenteDigitos(cpf), telefone.trim());
        clienteDAO.atualizar(cliente);
    }

    public void excluirCliente(int id) {
        if (clienteDAO.clientePossuiContas(id)) {
            throw new IllegalArgumentException("Cliente com contas cadastradas nao pode ser excluido.");
        }
        clienteDAO.excluir(id);
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    public ContaCorrente cadastrarContaCorrente(String numeroConta, int clienteId, double saldoInicial, double limiteCheque) {
        validarConta(numeroConta, saldoInicial);
        if (limiteCheque < 0) {
            throw new IllegalArgumentException("O limite nao pode ser negativo.");
        }
        validarNumeroContaUnico(numeroConta);
        Cliente cliente = buscarClienteObrigatorio(clienteId);
        ContaCorrente conta = new ContaCorrente(numeroConta.trim(), cliente, saldoInicial, limiteCheque);
        contaCorrenteDAO.salvar(conta);
        if (saldoInicial > 0) {
            transacaoDAO.inserir(novaTransacao(conta, "Saldo inicial da conta corrente", saldoInicial));
        }
        return conta;
    }

    public ContaPoupanca cadastrarContaPoupanca(String numeroConta, int clienteId, double saldoInicial, double taxaRendimento) {
        validarConta(numeroConta, saldoInicial);
        if (taxaRendimento < 0) {
            throw new IllegalArgumentException("A taxa de rendimento nao pode ser negativa.");
        }
        validarNumeroContaUnico(numeroConta);
        Cliente cliente = buscarClienteObrigatorio(clienteId);
        ContaPoupanca conta = new ContaPoupanca(numeroConta.trim(), cliente, saldoInicial, taxaRendimento);
        contaPoupancaDAO.salvar(conta);
        if (saldoInicial > 0) {
            transacaoDAO.inserir(novaTransacao(conta, "Saldo inicial da conta poupanca", saldoInicial));
        }
        return conta;
    }

    public void depositar(String tipoConta, String numeroConta, double valor) {
        validarValorOperacao(valor);
        ContaBancaria conta = buscarContaObrigatoria(tipoConta, numeroConta);
        conta.depositar(valor);
        atualizarSaldo(conta);
        transacaoDAO.inserir(novaTransacao(conta, "Deposito", valor));
    }

    public void sacar(String tipoConta, String numeroConta, double valor) {
        validarValorOperacao(valor);
        ContaBancaria conta = buscarContaObrigatoria(tipoConta, numeroConta);
        conta.sacar(valor);
        atualizarSaldo(conta);
        transacaoDAO.inserir(novaTransacao(conta, "Saque", -valor));
    }

    public void transferir(String tipoOrigem, String numeroOrigem, String tipoDestino, String numeroDestino, double valor) {
        validarValorOperacao(valor);
        if (tipoOrigem.equalsIgnoreCase(tipoDestino) && numeroOrigem.trim().equalsIgnoreCase(numeroDestino.trim())) {
            throw new IllegalArgumentException("Conta de origem e destino devem ser diferentes.");
        }

        ContaBancaria origem = buscarContaObrigatoria(tipoOrigem, numeroOrigem);
        ContaBancaria destino = buscarContaObrigatoria(tipoDestino, numeroDestino);
        origem.sacar(valor);
        destino.depositar(valor);
        atualizarSaldo(origem);
        atualizarSaldo(destino);
        transacaoDAO.inserir(novaTransacao(origem, "Transferencia enviada para " + destino.getNumeroConta(), -valor));
        transacaoDAO.inserir(novaTransacao(destino, "Transferencia recebida de " + origem.getNumeroConta(), valor));
    }

    public double aplicarRendimento(String numeroConta) {
        ContaPoupanca conta = contaPoupancaDAO.buscarPorNumero(numeroConta.trim())
                .orElseThrow(() -> new IllegalArgumentException("Conta poupanca nao encontrada."));
        double rendimento = conta.aplicarRendimento();
        if (rendimento <= 0) {
            throw new IllegalArgumentException("A conta nao possui rendimento a aplicar.");
        }
        contaPoupancaDAO.atualizarSaldo(conta);
        transacaoDAO.inserir(novaTransacao(conta, "Rendimento aplicado", rendimento));
        return rendimento;
    }

    public Optional<ContaBancaria> buscarConta(String tipoConta, String numeroConta) {
        if (ValidacaoUtil.textoVazio(numeroConta)) {
            return Optional.empty();
        }
        if (ContaCorrente.TIPO.equalsIgnoreCase(tipoConta)) {
            return contaCorrenteDAO.buscarPorNumero(numeroConta.trim()).map(conta -> conta);
        }
        if (ContaPoupanca.TIPO.equalsIgnoreCase(tipoConta)) {
            return contaPoupancaDAO.buscarPorNumero(numeroConta.trim()).map(conta -> conta);
        }
        return Optional.empty();
    }

    public List<ContaCorrente> listarContasCorrentes() {
        return contaCorrenteDAO.listarTodos();
    }

    public List<ContaPoupanca> listarContasPoupanca() {
        return contaPoupancaDAO.listarTodos();
    }

    public List<ContaBancaria> listarTodasContas() {
        List<ContaBancaria> contas = new ArrayList<>();
        contas.addAll(listarContasCorrentes());
        contas.addAll(listarContasPoupanca());
        return contas;
    }

    public List<Transacao> gerarExtrato(String tipoConta, String numeroConta) {
        ContaBancaria conta = buscarConta(tipoConta, numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta nao encontrada."));
        return transacaoDAO.listarPorConta(conta.getId(), conta.getTipoConta());
    }

    public double calcularPatrimonioTotal() {
        return listarTodasContas().stream().mapToDouble(ContaBancaria::getSaldo).sum();
    }

    public RelatorioBanco gerarRelatorioGeral() {
        List<ContaBancaria> contas = listarTodasContas();
        double patrimonio = contas.stream().mapToDouble(ContaBancaria::getSaldo).sum();
        ContaBancaria maior = contas.stream().max(Comparator.comparingDouble(ContaBancaria::getSaldo)).orElse(null);
        ContaBancaria menor = contas.stream().min(Comparator.comparingDouble(ContaBancaria::getSaldo)).orElse(null);
        return new RelatorioBanco(contas.size(), patrimonio, maior, menor);
    }

    private void validarCliente(String nome, String cpf, String telefone, int idIgnorado) {
        if (ValidacaoUtil.textoVazio(nome) || ValidacaoUtil.textoVazio(cpf) || ValidacaoUtil.textoVazio(telefone)) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatorios.");
        }
        String cpfLimpo = ValidacaoUtil.somenteDigitos(cpf);
        if (!ValidacaoUtil.cpfValido(cpfLimpo)) {
            throw new IllegalArgumentException("CPF invalido.");
        }
        if (clienteDAO.cpfExiste(cpfLimpo, idIgnorado)) {
            throw new IllegalArgumentException("CPF ja cadastrado.");
        }
    }

    private void validarConta(String numeroConta, double saldoInicial) {
        if (ValidacaoUtil.textoVazio(numeroConta)) {
            throw new IllegalArgumentException("Informe o numero da conta.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo inicial nao pode ser negativo.");
        }
    }

    private void validarNumeroContaUnico(String numeroConta) {
        String numero = numeroConta.trim();
        if (contaCorrenteDAO.numeroExiste(numero) || contaPoupancaDAO.numeroExiste(numero)) {
            throw new IllegalArgumentException("Numero de conta ja cadastrado.");
        }
    }

    private void validarValorOperacao(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
    }

    private Cliente buscarClienteObrigatorio(int clienteId) {
        return clienteDAO.buscarPorId(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente nao encontrado."));
    }

    private ContaBancaria buscarContaObrigatoria(String tipoConta, String numeroConta) {
        return buscarConta(tipoConta, numeroConta)
                .orElseThrow(() -> new IllegalArgumentException("Conta nao encontrada."));
    }

    private void atualizarSaldo(ContaBancaria conta) {
        if (conta instanceof ContaCorrente corrente) {
            contaCorrenteDAO.atualizarSaldo(corrente);
        } else if (conta instanceof ContaPoupanca poupanca) {
            contaPoupancaDAO.atualizarSaldo(poupanca);
        }
    }

    private Transacao novaTransacao(ContaBancaria conta, String descricao, double valor) {
        return new Transacao(0, conta.getId(), conta.getTipoConta(), descricao, valor, LocalDateTime.now());
    }
}
