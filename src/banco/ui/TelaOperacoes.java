package banco.ui;

import banco.model.ContaCorrente;
import banco.model.ContaPoupanca;
import banco.service.BancoService;
import banco.util.AppTheme;
import banco.util.DialogUtil;
import banco.util.MoedaUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class TelaOperacoes extends JFrame {
    private final BancoService bancoService = new BancoService();
    private final JComboBox<String> comboOperacao = new JComboBox<>(new String[]{"Deposito", "Saque", "Transferencia"});
    private final JComboBox<String> comboTipoOrigem = new JComboBox<>(new String[]{ContaCorrente.TIPO, ContaPoupanca.TIPO});
    private final JTextField campoContaOrigem = new JTextField(16);
    private final JTextField campoValor = new JTextField(12);
    private final JComboBox<String> comboTipoDestino = new JComboBox<>(new String[]{ContaCorrente.TIPO, ContaPoupanca.TIPO});
    private final JTextField campoContaDestino = new JTextField(16);
    private final JLabel labelSaldo = new JLabel("Saldo: -");
    private final JPanel painelDestino = new JPanel(new GridBagLayout());

    public TelaOperacoes() {
        setTitle("Operacoes Bancarias");
        setSize(620, 440);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        montarLayout();
        configurarEventos();
        atualizarDestino();
        AppTheme.aplicarFrame(this);
    }

    private void montarLayout() {
        JPanel raiz = AppTheme.painelComMargem();
        raiz.setLayout(new BorderLayout(0, 14));
        raiz.add(montarFormulario(), BorderLayout.CENTER);
        raiz.add(montarAcoes(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel montarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        adicionarCampo(formulario, gbc, 0, "Operacao", comboOperacao);
        adicionarCampo(formulario, gbc, 1, "Tipo da conta", comboTipoOrigem);
        adicionarCampo(formulario, gbc, 2, "Conta", campoContaOrigem);
        adicionarCampo(formulario, gbc, 3, "Valor", campoValor);

        labelSaldo.setFont(labelSaldo.getFont().deriveFont(16f));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        formulario.add(labelSaldo, gbc);
        gbc.gridwidth = 1;

        painelDestino.setOpaque(false);
        GridBagConstraints destinoGbc = new GridBagConstraints();
        destinoGbc.insets = new Insets(6, 6, 6, 6);
        destinoGbc.fill = GridBagConstraints.HORIZONTAL;
        adicionarCampo(painelDestino, destinoGbc, 0, "Tipo destino", comboTipoDestino);
        adicionarCampo(painelDestino, destinoGbc, 1, "Conta destino", campoContaDestino);
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formulario.add(painelDestino, gbc);

        return formulario;
    }

    private JPanel montarAcoes() {
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acoes.setOpaque(false);
        JButton consultar = new JButton("Consultar saldo");
        JButton executar = new JButton("Executar");
        AppTheme.destacarBotao(executar);
        consultar.addActionListener(event -> consultarSaldo());
        executar.addActionListener(event -> executarOperacao());
        acoes.add(consultar);
        acoes.add(executar);
        return acoes;
    }

    private void configurarEventos() {
        comboOperacao.addActionListener(event -> atualizarDestino());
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

    private void atualizarDestino() {
        boolean transferencia = "Transferencia".equals(comboOperacao.getSelectedItem());
        painelDestino.setVisible(transferencia);
        revalidate();
        repaint();
    }

    private void executarOperacao() {
        try {
            String operacao = (String) comboOperacao.getSelectedItem();
            String tipoOrigem = (String) comboTipoOrigem.getSelectedItem();
            double valor = MoedaUtil.converter(campoValor.getText());
            if ("Deposito".equals(operacao)) {
                bancoService.depositar(tipoOrigem, campoContaOrigem.getText(), valor);
            } else if ("Saque".equals(operacao)) {
                bancoService.sacar(tipoOrigem, campoContaOrigem.getText(), valor);
            } else {
                bancoService.transferir(
                        tipoOrigem,
                        campoContaOrigem.getText(),
                        (String) comboTipoDestino.getSelectedItem(),
                        campoContaDestino.getText(),
                        valor
                );
            }
            DialogUtil.sucesso(this, "Operacao realizada com sucesso.");
            consultarSaldo();
            campoValor.setText("");
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }

    private void consultarSaldo() {
        try {
            bancoService.buscarConta((String) comboTipoOrigem.getSelectedItem(), campoContaOrigem.getText())
                    .ifPresentOrElse(
                            conta -> labelSaldo.setText("Saldo: " + MoedaUtil.formatar(conta.getSaldo())),
                            () -> labelSaldo.setText("Saldo: conta nao encontrada")
                    );
        } catch (Exception e) {
            DialogUtil.erro(this, e);
        }
    }
}
