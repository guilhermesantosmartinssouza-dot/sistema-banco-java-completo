package banco.ui;

import banco.model.Cliente;
import banco.service.BancoService;
import banco.util.AppTheme;
import banco.util.DialogUtil;

import javax.swing.JButton;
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
import java.util.ArrayList;
import java.util.List;

public class TelaCadastroCliente extends JFrame {
    private final BancoService bancoService = new BancoService();
    private final JTextField campoNome = new JTextField(24);
    private final JTextField campoCpf = new JTextField(16);
    private final JTextField campoTelefone = new JTextField(16);
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"ID", "Nome", "CPF", "Telefone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Cliente> clientes = new ArrayList<>();
    private Cliente clienteSelecionado;

    public TelaCadastroCliente() {
        setTitle("Cadastro de Clientes");
        setSize(820, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        carregarClientes();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.add(montarFormulario(), BorderLayout.NORTH);
        tabela.setRowHeight(26);
        tabela.getSelectionModel().addListSelectionListener(event -> selecionarCliente());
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
        adicionarCampo(formulario, gbc, 0, "Nome", campoNome);
        adicionarCampo(formulario, gbc, 1, "CPF", campoCpf);
        adicionarCampo(formulario, gbc, 2, "Telefone", campoTelefone);
        return formulario;
    }

    private JPanel montarAcoes() {
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton salvar = new JButton("Salvar");
        JButton limpar = new JButton("Limpar");
        JButton excluir = new JButton("Excluir");
        JButton atualizar = new JButton("Atualizar");
        AppTheme.destacarBotao(salvar);
        salvar.addActionListener(event -> salvar());
        limpar.addActionListener(event -> limparFormulario());
        excluir.addActionListener(event -> excluir());
        atualizar.addActionListener(event -> carregarClientes());
        acoes.add(salvar);
        acoes.add(limpar);
        acoes.add(excluir);
        acoes.add(atualizar);
        return acoes;
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int coluna, String label, JTextField campo) {
        gbc.gridy = 0;
        gbc.gridx = coluna * 2;
        gbc.weightx = 0;
        painel.add(new JLabel(label), gbc);
        gbc.gridx = coluna * 2 + 1;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }

    private void salvar() {
        try {
            if (clienteSelecionado == null) {
                bancoService.cadastrarCliente(campoNome.getText(), campoCpf.getText(), campoTelefone.getText());
                DialogUtil.sucesso(this, "Cliente cadastrado.");
            } else {
                bancoService.atualizarCliente(clienteSelecionado.getId(), campoNome.getText(), campoCpf.getText(), campoTelefone.getText());
                DialogUtil.sucesso(this, "Cliente atualizado.");
            }
            limparFormulario();
            carregarClientes();
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void excluir() {
        if (clienteSelecionado == null) {
            DialogUtil.aviso(this, "Selecione um cliente.");
            return;
        }
        if (DialogUtil.confirmar(this, "Excluir cliente selecionado?")) {
            try {
                bancoService.excluirCliente(clienteSelecionado.getId());
                DialogUtil.sucesso(this, "Cliente excluido.");
                limparFormulario();
                carregarClientes();
            } catch (Exception e) {
                DialogUtil.erro(this, e);
            }
        }
    }

    private void carregarClientes() {
        try {
            clientes = bancoService.listarClientes();
            modelo.setRowCount(0);
            for (Cliente cliente : clientes) {
                modelo.addRow(new Object[]{cliente.getId(), cliente.getNome(), cliente.getCpf(), cliente.getTelefone()});
            }
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void selecionarCliente() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= clientes.size()) {
            return;
        }
        int modeloLinha = tabela.convertRowIndexToModel(linha);
        clienteSelecionado = clientes.get(modeloLinha);
        campoNome.setText(clienteSelecionado.getNome());
        campoCpf.setText(clienteSelecionado.getCpf());
        campoTelefone.setText(clienteSelecionado.getTelefone());
    }

    private void limparFormulario() {
        clienteSelecionado = null;
        campoNome.setText("");
        campoCpf.setText("");
        campoTelefone.setText("");
        tabela.clearSelection();
    }
}
