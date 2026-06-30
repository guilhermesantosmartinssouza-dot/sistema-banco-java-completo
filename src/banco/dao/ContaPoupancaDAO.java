package banco.dao;

import banco.model.ContaPoupanca;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ContaPoupancaDAO {
    public ContaPoupanca salvar(ContaPoupanca conta) {
        conta.setId(MemoriaBanco.novoContaPoupancaId());
        MemoriaBanco.contasPoupanca.add(conta);
        return conta;
    }

    public void atualizarSaldo(ContaPoupanca conta) {
        buscarPorId(conta.getId()).ifPresent(c -> c.setSaldo(conta.getSaldo()));
    }

    public Optional<ContaPoupanca> buscarPorNumero(String numeroConta) {
        return MemoriaBanco.contasPoupanca.stream()
                .filter(conta -> conta.getNumeroConta().equalsIgnoreCase(numeroConta))
                .findFirst();
    }

    public Optional<ContaPoupanca> buscarPorId(int id) {
        return MemoriaBanco.contasPoupanca.stream()
                .filter(conta -> conta.getId() == id)
                .findFirst();
    }

    public boolean numeroExiste(String numeroConta) {
        return MemoriaBanco.contasPoupanca.stream()
                .anyMatch(conta -> conta.getNumeroConta().equalsIgnoreCase(numeroConta));
    }

    public List<ContaPoupanca> listarTodos() {
        List<ContaPoupanca> lista = new ArrayList<>(MemoriaBanco.contasPoupanca);
        lista.sort(Comparator.comparing(ContaPoupanca::getNumeroConta, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }
}
