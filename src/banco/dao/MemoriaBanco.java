package banco.dao;

import banco.model.Cliente;
import banco.model.ContaCorrente;
import banco.model.ContaPoupanca;
import banco.model.Transacao;
import banco.model.Usuario;
import banco.util.PasswordUtil;

import java.util.ArrayList;
import java.util.List;

final class MemoriaBanco {
    static final List<Usuario> usuarios = new ArrayList<>();
    static final List<Cliente> clientes = new ArrayList<>();
    static final List<ContaCorrente> contasCorrentes = new ArrayList<>();
    static final List<ContaPoupanca> contasPoupanca = new ArrayList<>();
    static final List<Transacao> transacoes = new ArrayList<>();

    private static int proximoUsuarioId = 1;
    private static int proximoClienteId = 1;
    private static int proximoContaCorrenteId = 1;
    private static int proximoContaPoupancaId = 1;
    private static int proximaTransacaoId = 1;

    private MemoriaBanco() {}

    static synchronized int novoUsuarioId() { return proximoUsuarioId++; }
    static synchronized int novoClienteId() { return proximoClienteId++; }
    static synchronized int novoContaCorrenteId() { return proximoContaCorrenteId++; }
    static synchronized int novoContaPoupancaId() { return proximoContaPoupancaId++; }
    static synchronized int novaTransacaoId() { return proximaTransacaoId++; }

    static synchronized void inicializarDadosPadrao() {
        if (!usuarios.isEmpty()) {
            return;
        }
        usuarios.add(new Usuario(
                novoUsuarioId(),
                "guilherme",
                PasswordUtil.gerarHash("123456"),
                "Guilherme Santos",
                Usuario.PERFIL_ADMIN
        ));
    }
}
