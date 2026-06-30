package banco.dao;

import banco.model.ContaCorrente;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ContaCorrenteDAO {
    public ContaCorrente salvar(ContaCorrente conta) {
        conta.setId(MemoriaBanco.novoContaCorrenteId());
        MemoriaBanco.contasCorrentes.add(conta);
        return conta;
    }

    public void atualizarSaldo(ContaCorrente conta) {
        buscarPorId(conta.getId()).ifPresent(c -> c.setSaldo(conta.getSaldo()));
    }

    public Optional<ContaCorrente> buscarPorNumero(String numeroConta) {
        return MemoriaBanco.contasCorrentes.stream()
                .filter(conta -> conta.getNumeroConta().equalsIgnoreCase(numeroConta))
                .findFirst();
    }

    public Optional<ContaCorrente> buscarPorId(int id) {
        return MemoriaBanco.contasCorrentes.stream()
                .filter(conta -> conta.getId() == id)
                .findFirst();
    }

    public boolean numeroExiste(String numeroConta) {
        return MemoriaBanco.contasCorrentes.stream()
                .anyMatch(conta -> conta.getNumeroConta().equalsIgnoreCase(numeroConta));
    }

    public List<ContaCorrente> listarTodos() {
        List<ContaCorrente> lista = new ArrayList<>(MemoriaBanco.contasCorrentes);
        lista.sort(Comparator.comparing(ContaCorrente::getNumeroConta, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }
}
