package br.edu.chamados.ui;

import br.edu.chamados.model.Chamado;
import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Situacao;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.UsuarioService;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Formulário do chamado, usado em três modos: novo, visualizar (somente leitura) e alterar (admin).
 */
public class ChamadoDialog extends JDialog {

    private enum Modo { NOVO, VISUALIZAR, EDITAR }

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Modo modo;
    private final Usuario logado;
    private final Chamado chamado;
    private final UsuarioService usuarioService;
    private final ChamadoService chamadoService;

    private final JTextField txtTitulo = new JTextField(35);
    private final JTextArea txtDescricao = new JTextArea(8, 35);
    private final JComboBox<Situacao> cbSituacao = new JComboBox<>(Situacao.values());
    private final JLabel lblEtapa = new JLabel();
    private final JComboBox<Usuario> cbAtribuido = new JComboBox<>();
    private final JButton btnAvancar = new JButton("Encaminhar para próxima etapa ▶");

    private Funcao etapa;
    private boolean salvo = false;

    // ---- pontos de entrada ----

    public static boolean novo(Window pai, Usuario logado, UsuarioService us, ChamadoService cs) {
        ChamadoDialog d = new ChamadoDialog(pai, Modo.NOVO, logado, null, us, cs);
        d.setVisible(true);
        return d.salvo;
    }

    public static void visualizar(Window pai, Chamado chamado) {
        new ChamadoDialog(pai, Modo.VISUALIZAR, null, chamado, null, null).setVisible(true);
    }

    public static boolean editar(Window pai, Usuario logado, Chamado chamado, UsuarioService us, ChamadoService cs) {
        ChamadoDialog d = new ChamadoDialog(pai, Modo.EDITAR, logado, chamado, us, cs);
        d.setVisible(true);
        return d.salvo;
    }

    // ---- construção ----

    private ChamadoDialog(Window pai, Modo modo, Usuario logado, Chamado chamado,
                          UsuarioService usuarioService, ChamadoService chamadoService) {
        super(pai, titulo(modo, chamado), ModalityType.APPLICATION_MODAL);
        this.modo = modo;
        this.logado = logado;
        this.chamado = chamado;
        this.usuarioService = usuarioService;
        this.chamadoService = chamadoService;

        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        int y = 0;

        if (chamado != null) {
            form.add(new JLabel("Criado por:"), Telas.gbc(0, y));
            form.add(new JLabel(chamado.getCriador().getNome() + "  em  " + chamado.getDataCriacao().format(FORMATO_DATA)), Telas.gbc(1, y++));
        }

        form.add(new JLabel("Título:"), Telas.gbc(0, y));
        form.add(txtTitulo, Telas.gbc(1, y++));

        GridBagConstraints gDesc = Telas.gbc(1, y);
        gDesc.fill = GridBagConstraints.BOTH;
        gDesc.weighty = 1;
        GridBagConstraints gLblDesc = Telas.gbc(0, y++);
        gLblDesc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Descrição:"), gLblDesc);
        form.add(new JScrollPane(txtDescricao), gDesc);

        if (modo == Modo.NOVO) {
            // O chamado nasce na etapa Cliente, atribuído ao cliente solicitante
            etapa = Funcao.CLIENTE;
            form.add(new JLabel("Cliente solicitante:"), Telas.gbc(0, y));
            form.add(cbAtribuido, Telas.gbc(1, y++));
            carregarAtribuiveis(logado.getFuncao() == Funcao.CLIENTE ? logado : null);
        } else {
            etapa = chamado.getEtapa();
            form.add(new JLabel("Situação:"), Telas.gbc(0, y));
            form.add(cbSituacao, Telas.gbc(1, y++));

            JPanel pEtapa = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            pEtapa.add(lblEtapa);
            if (modo == Modo.EDITAR) {
                pEtapa.add(Box.createHorizontalStrut(12));
                pEtapa.add(btnAvancar);
                btnAvancar.addActionListener(e -> avancarEtapa());
            }
            form.add(new JLabel("Etapa:"), Telas.gbc(0, y));
            form.add(pEtapa, Telas.gbc(1, y++));

            form.add(new JLabel("Atribuído a:"), Telas.gbc(0, y));
            form.add(cbAtribuido, Telas.gbc(1, y++));

            JLabel fluxo = new JLabel("Fluxo: Cliente → Analista → Desenvolvedor → Testador → Cliente");
            fluxo.setFont(fluxo.getFont().deriveFont(Font.ITALIC, 11f));
            form.add(fluxo, Telas.gbc(1, y++));

            txtTitulo.setText(chamado.getTitulo());
            txtDescricao.setText(chamado.getDescricao());
            cbSituacao.setSelectedItem(chamado.getSituacao());
            atualizarLabelEtapa();

            if (modo == Modo.VISUALIZAR) {
                cbAtribuido.addItem(chamado.getAtribuido());
                txtTitulo.setEditable(false);
                txtDescricao.setEditable(false);
                cbSituacao.setEnabled(false);
                cbAtribuido.setEnabled(false);
            } else {
                carregarAtribuiveis(chamado.getAtribuido());
            }
        }

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (modo == Modo.VISUALIZAR) {
            JButton btnFechar = new JButton("Fechar");
            btnFechar.addActionListener(e -> dispose());
            botoes.add(btnFechar);
        } else {
            JButton btnCancelar = new JButton("Cancelar");
            JButton btnSalvar = new JButton("Salvar");
            btnCancelar.addActionListener(e -> dispose());
            btnSalvar.addActionListener(e -> salvar());
            botoes.add(btnCancelar);
            botoes.add(btnSalvar);
            getRootPane().setDefaultButton(btnSalvar);
        }

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(form, BorderLayout.CENTER);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(pai);
    }

    private static String titulo(Modo modo, Chamado c) {
        return switch (modo) {
            case NOVO -> "Novo chamado";
            case VISUALIZAR -> "Chamado nº " + c.getId();
            case EDITAR -> "Alterar chamado nº " + c.getId();
        };
    }

    /** Preenche o combo com os usuários cuja função corresponde à etapa atual. */
    private void carregarAtribuiveis(Usuario selecionar) {
        cbAtribuido.removeAllItems();
        for (Usuario u : usuarioService.listarPorFuncao(etapa)) {
            cbAtribuido.addItem(u);
            if (u.equals(selecionar)) cbAtribuido.setSelectedItem(u);
        }
    }

    private void atualizarLabelEtapa() {
        lblEtapa.setText("<html><b>" + etapa + "</b></html>");
        btnAvancar.setText("Encaminhar para " + etapa.proxima() + " ▶");
    }

    /** Move o chamado para a próxima etapa do fluxo e sugere a nova situação. */
    private void avancarEtapa() {
        Funcao anterior = etapa;
        etapa = etapa.proxima();
        carregarAtribuiveis(null);
        cbSituacao.setSelectedItem(ChamadoService.situacaoSugerida(etapa, anterior == Funcao.TESTADOR));
        atualizarLabelEtapa();
        if (cbAtribuido.getItemCount() == 0) {
            Telas.info(this, "Não há usuários com a função " + etapa + " cadastrados.\n"
                    + "Cadastre um em \"Gerenciar usuários\".");
        }
        pack();
    }

    private void salvar() {
        Usuario atribuido = (Usuario) cbAtribuido.getSelectedItem();
        Long atribuidoId = atribuido == null ? null : atribuido.getId();
        try {
            if (modo == Modo.NOVO) {
                chamadoService.criar(logado, txtTitulo.getText(), txtDescricao.getText(), atribuidoId);
            } else {
                chamadoService.alterar(logado, chamado.getId(), txtTitulo.getText(), txtDescricao.getText(),
                        (Situacao) cbSituacao.getSelectedItem(), etapa, atribuidoId);
            }
            salvo = true;
            dispose();
        } catch (Exception e) {
            Telas.erro(this, e);
        }
    }
}
