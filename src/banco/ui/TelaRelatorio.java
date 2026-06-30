package banco.ui;

import banco.model.ContaBancaria;
import banco.model.RelatorioBanco;
import banco.service.BancoService;
import banco.util.AppTheme;
import banco.util.DialogUtil;
import banco.util.MoedaUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class TelaRelatorio extends JFrame {
    private final BancoService bancoService = new BancoService();
    private final JLabel totalContas = new JLabel("Total de contas: -");
    private final JLabel patrimonio = new JLabel("Patrimonio total: -");
    private final JLabel maiorSaldo = new JLabel("Maior saldo: -");
    private final JLabel menorSaldo = new JLabel("Menor saldo: -");
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Tipo", "Numero", "Cliente", "Saldo"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaRelatorio() {
        setTitle("Relatorio Geral");
        setSize(860, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        atualizar();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.add(montarIndicadores(), BorderLayout.NORTH);
        tabela.setRowHeight(26);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(montarAcoes(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel montarIndicadores() {
        JPanel painel = new JPanel(new GridLayout(2, 2, 10, 10));
        painel.setOpaque(false);
        totalContas.setFont(totalContas.getFont().deriveFont(16f));
        patrimonio.setFont(patrimonio.getFont().deriveFont(16f));
        maiorSaldo.setFont(maiorSaldo.getFont().deriveFont(16f));
        menorSaldo.setFont(menorSaldo.getFont().deriveFont(16f));
        painel.add(totalContas);
        painel.add(patrimonio);
        painel.add(maiorSaldo);
        painel.add(menorSaldo);
        return painel;
    }

    private JPanel montarAcoes() {
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton atualizar = new JButton("Atualizar");
        AppTheme.destacarBotao(atualizar);
        atualizar.addActionListener(event -> atualizar());
        acoes.add(atualizar);
        return acoes;
    }

    private void atualizar() {
        try {
            RelatorioBanco relatorio = bancoService.gerarRelatorioGeral();
            totalContas.setText("Total de contas: " + relatorio.getTotalContas());
            patrimonio.setText("Patrimonio total: " + MoedaUtil.formatar(relatorio.getPatrimonioTotal()));
            maiorSaldo.setText("Maior saldo: " + formatarDestaque(relatorio.getMaiorSaldo()));
            menorSaldo.setText("Menor saldo: " + formatarDestaque(relatorio.getMenorSaldo()));

            List<ContaBancaria> contas = bancoService.listarTodasContas();
            modelo.setRowCount(0);
            for (ContaBancaria conta : contas) {
                modelo.addRow(new Object[]{
                        conta.getTipoConta(),
                        conta.getNumeroConta(),
                        conta.getCliente().getNome(),
                        MoedaUtil.formatar(conta.getSaldo())
                });
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private String formatarDestaque(ContaBancaria conta) {
        if (conta == null) {
            return "-";
        }
        return conta.getNumeroConta() + " (" + MoedaUtil.formatar(conta.getSaldo()) + ")";
    }
}
