package banco.dao;

import banco.model.Transacao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TransacaoDAO {
    public void inserir(Transacao transacao) {
        transacao.setId(MemoriaBanco.novaTransacaoId());
        MemoriaBanco.transacoes.add(transacao);
    }

    public List<Transacao> listarPorConta(int contaId, String tipoConta) {
        List<Transacao> lista = new ArrayList<>();
        for (Transacao transacao : MemoriaBanco.transacoes) {
            if (transacao.getContaId() == contaId && transacao.getTipoConta().equalsIgnoreCase(tipoConta)) {
                lista.add(transacao);
            }
        }
        lista.sort(Comparator.comparing(Transacao::getDataHora).reversed()
                .thenComparing(Comparator.comparingInt(Transacao::getId).reversed()));
        return lista;
    }
}
