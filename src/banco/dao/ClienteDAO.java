package banco.dao;

import banco.model.Cliente;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ClienteDAO {
    public Cliente salvar(Cliente cliente) {
        cliente.setId(MemoriaBanco.novoClienteId());
        MemoriaBanco.clientes.add(cliente);
        return cliente;
    }

    public void atualizar(Cliente cliente) {
        buscarPorId(cliente.getId()).ifPresent(c -> {
            c.setNome(cliente.getNome());
            c.setCpf(cliente.getCpf());
            c.setTelefone(cliente.getTelefone());
        });
    }

    public void excluir(int id) {
        MemoriaBanco.clientes.removeIf(cliente -> cliente.getId() == id);
    }

    public Optional<Cliente> buscarPorId(int id) {
        return MemoriaBanco.clientes.stream()
                .filter(cliente -> cliente.getId() == id)
                .findFirst();
    }

    public boolean cpfExiste(String cpf, int idIgnorado) {
        return MemoriaBanco.clientes.stream()
                .anyMatch(cliente -> cliente.getId() != idIgnorado && cliente.getCpf().equals(cpf));
    }

    public boolean clientePossuiContas(int clienteId) {
        boolean possuiCorrente = MemoriaBanco.contasCorrentes.stream()
                .anyMatch(conta -> conta.getCliente().getId() == clienteId);
        boolean possuiPoupanca = MemoriaBanco.contasPoupanca.stream()
                .anyMatch(conta -> conta.getCliente().getId() == clienteId);
        return possuiCorrente || possuiPoupanca;
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>(MemoriaBanco.clientes);
        lista.sort(Comparator.comparing(Cliente::getNome, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }
}
