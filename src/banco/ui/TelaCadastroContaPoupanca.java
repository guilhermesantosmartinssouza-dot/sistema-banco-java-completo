package banco.ui;

import banco.model.Cliente;
import banco.model.ContaPoupanca;
import banco.service.BancoService;
import banco.util.AppTheme;
import banco.util.DialogUtil;
import banco.util.MoedaUtil;
import banco.util.NumeroUtil;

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
import java.util.List;

public class TelaCadastroContaPoupanca extends JFrame {
    private final BancoService bancoService = new BancoService();
    private final JTextField campoNumero = new JTextField(14);
    private final JTextField campoSaldo = new JTextField("0,00", 12);
    private final JTextField campoTaxa = new JTextField("0,50", 12);
    private final JComboBox<Cliente> comboClientes = new JComboBox<>();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Numero", "Cliente", "Saldo", "Taxa %"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaCadastroContaPoupanca() {
        setTitle("Cadastro de Conta Poupanca");
        setSize(850, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        carregarDados();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.add(montarFormulario(), BorderLayout.NORTH);
        tabela.setRowHeight(26);
        raiz.add(new JScrollPane(tabela), BorderLayout.CENTER);
        raiz.add(montarAcoes(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel montarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        adicionarCampo(formulario, gbc, 0, "Numero", campoNumero);
        adicionarCampo(formulario, gbc, 1, "Cliente", comboClientes);
        adicionarCampo(formulario, gbc, 2, "Saldo inicial", campoSaldo);
        adicionarCampo(formulario, gbc, 3, "Taxa rendimento (%)", campoTaxa);
        return formulario;
    }

    private JPanel montarAcoes() {
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton cadastrar = new JButton("Cadastrar");
        JButton limpar = new JButton("Limpar");
        JButton atualizar = new JButton("Atualizar");
        AppTheme.destacarBotao(cadastrar);
        cadastrar.addActionListener(event -> cadastrar());
        limpar.addActionListener(event -> limpar());
        atualizar.addActionListener(event -> carregarDados());
        acoes.add(cadastrar);
        acoes.add(limpar);
        acoes.add(atualizar);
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

    private void cadastrar() {
        Cliente cliente = (Cliente) comboClientes.getSelectedItem();
        if (cliente == null) {
            DialogUtil.aviso(this, "Cadastre um cliente antes de criar a conta.");
            return;
        }
        try {
            double saldo = MoedaUtil.converter(campoSaldo.getText());
            double taxa = NumeroUtil.converterDecimal(campoTaxa.getText());
            bancoService.cadastrarContaPoupanca(campoNumero.getText(), cliente.getId(), saldo, taxa);
            DialogUtil.sucesso(this, "Conta poupanca cadastrada.");
            limpar();
            carregarContas();
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void carregarDados() {
        carregarClientes();
        carregarContas();
    }

    private void carregarClientes() {
        try {
            comboClientes.removeAllItems();
            for (Cliente cliente : bancoService.listarClientes()) {
                comboClientes.addItem(cliente);
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void carregarContas() {
        try {
            modelo.setRowCount(0);
            List<ContaPoupanca> contas = bancoService.listarContasPoupanca();
            for (ContaPoupanca conta : contas) {
                modelo.addRow(new Object[]{
                        conta.getNumeroConta(),
                        conta.getCliente().getNome(),
                        MoedaUtil.formatar(conta.getSaldo()),
                        String.format("%.4f", conta.getTaxaRendimento())
                });
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void limpar() {
        campoNumero.setText("");
        campoSaldo.setText("0,00");
        campoTaxa.setText("0,50");
        if (comboClientes.getItemCount() > 0) {
            comboClientes.setSelectedIndex(0);
        }
    }
}
