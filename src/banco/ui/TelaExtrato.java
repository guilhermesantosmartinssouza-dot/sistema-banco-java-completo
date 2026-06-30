package banco.ui;

import banco.model.ContaBancaria;
import banco.model.ContaCorrente;
import banco.model.ContaPoupanca;
import banco.model.Transacao;
import banco.service.BancoService;
import banco.util.AppTheme;
import banco.util.DialogUtil;
import banco.util.MoedaUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TelaExtrato extends JFrame {
    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final BancoService bancoService = new BancoService();
    private final JComboBox<String> comboTipo = new JComboBox<>(new String[]{ContaCorrente.TIPO, ContaPoupanca.TIPO});
    private final JTextField campoConta = new JTextField(16);
    private final JLabel labelSaldo = new JLabel("Saldo: -");
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Data", "Descricao", "Valor"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaExtrato() {
        setTitle("Extrato");
        setSize(820, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.add(montarFiltros(), BorderLayout.NORTH);
        tabela.setRowHeight(26);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(montarAcoes(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel montarFiltros() {
        JPanel filtros = new JPanel(new GridBagLayout());
        filtros.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        adicionarCampo(filtros, gbc, 0, "Tipo", comboTipo);
        adicionarCampo(filtros, gbc, 1, "Conta", campoConta);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        labelSaldo.setFont(labelSaldo.getFont().deriveFont(16f));
        filtros.add(labelSaldo, gbc);
        return filtros;
    }

    private JPanel montarAcoes() {
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton carregar = new JButton("Carregar extrato");
        JButton rendimento = new JButton("Aplicar rendimento");
        AppTheme.destacarBotao(carregar);
        carregar.addActionListener(event -> carregarExtrato());
        rendimento.addActionListener(event -> aplicarRendimento());
        acoes.add(rendimento);
        acoes.add(carregar);
        return acoes;
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int linha, String label, java.awt.Component campo) {
        gbc.gridx = 0;
        gbc.gridy = linha;
        gbc.weightx = 0;
        painel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }

    private void carregarExtrato() {
        try {
            String tipo = (String) comboTipo.getSelectedItem();
            ContaBancaria conta = bancoService.buscarConta(tipo, campoConta.getText())
                    .orElseThrow(() -> new IllegalArgumentException("Conta nao encontrada."));
            labelSaldo.setText("Saldo: " + MoedaUtil.formatar(conta.getSaldo()));
            List<Transacao> transacoes = bancoService.gerarExtrato(tipo, campoConta.getText());
            modelo.setRowCount(0);
            for (Transacao transacao : transacoes) {
                modelo.addRow(new Object[]{
                        transacao.getDataHora().format(FORMATADOR_DATA),
                        transacao.getDescricao(),
                        MoedaUtil.formatar(transacao.getValor())
                });
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void aplicarRendimento() {
        if (!ContaPoupanca.TIPO.equals(comboTipo.getSelectedItem())) {
            DialogUtil.aviso(this, "Rendimento disponivel apenas para conta poupanca.");
            return;
        }
        try {
            double rendimento = bancoService.aplicarRendimento(campoConta.getText());
            DialogUtil.sucesso(this, "Rendimento aplicado: " + MoedaUtil.formatar(rendimento));
            carregarExtrato();
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }
}
