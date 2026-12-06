package br.edu.chamados.ui;

import br.edu.chamados.model.Chamado;
import br.edu.chamados.model.Situacao;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela principal: lista de chamados com filtros. Os botões disponíveis dependem do perfil
 * (operador só visualiza, filtra e cria; administrador também altera, exclui e gerencia usuários).
 */
public class PrincipalFrame extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Usuario logado;
    private final UsuarioService usuarioService;
    private final ChamadoService chamadoService;
    private final JFrame telaLogin;

    private final JComboBox<Opcao<Situacao>> cbSituacao = new JComboBox<>();
    private final JComboBox<Opcao<Usuario>> cbCriador = new JComboBox<>();
    private final JComboBox<Opcao<Usuario>> cbAtribuido = new JComboBox<>();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nº", "Título", "Situação", "Etapa", "Criado por", "Atribuído a", "Criado em"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JLabel lblTotal = new JLabel();
    private List<Chamado> chamados = new ArrayList<>();

    public PrincipalFrame(Usuario logado, UsuarioService usuarioService, ChamadoService chamadoService, JFrame telaLogin) {
        super("Sistema de Chamados - " + logado.getNome() + " (" + logado.getPerfil() + ")");
        this.logado = logado;
        this.usuarioService = usuarioService;
        this.chamadoService = chamadoService;
        this.telaLogin = telaLogin;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelFiltros(), BorderLayout.NORTH);
        conteudo.add(criarTabela(), BorderLayout.CENTER);
        conteudo.add(criarPainelBotoes(), BorderLayout.SOUTH);
        setContentPane(conteudo);

        carregarCombosFiltro();
        pesquisar();
    }

    private JPanel criarPainelFiltros() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        p.setBorder(BorderFactory.createTitledBorder("Filtros"));

        cbSituacao.addItem(new Opcao<>("Todas", null));
        for (Situacao s : Situacao.values()) cbSituacao.addItem(new Opcao<>(s.toString(), s));

        JButton btnFiltrar = new JButton("Filtrar");
        JButton btnLimpar = new JButton("Limpar filtros");
        btnFiltrar.addActionListener(e -> pesquisar());
        btnLimpar.addActionListener(e -> {
            cbSituacao.setSelectedIndex(0);
            cbCriador.setSelectedIndex(0);
            cbAtribuido.setSelectedIndex(0);
            pesquisar();
        });

        p.add(new JLabel("Situação:"));
        p.add(cbSituacao);
        p.add(new JLabel("  Criador:"));
        p.add(cbCriador);
        p.add(new JLabel("  Atribuído a:"));
        p.add(cbAtribuido);
        p.add(btnFiltrar);
        p.add(btnLimpar);
        return p;
    }

    private JComponent criarTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.setAutoCreateRowSorter(true);
        int[] larguras = {40, 280, 170, 100, 150, 150, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (logado.isAdministrador()) editar(); else visualizar();
                }
            }
        });
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(tabela), BorderLayout.CENTER);
        p.add(lblTotal, BorderLayout.SOUTH);
        return p;
    }

    private JPanel criarPainelBotoes() {
        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovo = new JButton("Novo chamado");
        JButton btnVer = new JButton("Visualizar");
        btnNovo.addActionListener(e -> novo());
        btnVer.addActionListener(e -> visualizar());
        esquerda.add(btnNovo);
        esquerda.add(btnVer);

        if (logado.isAdministrador()) {
            JButton btnEditar = new JButton("Alterar chamado");
            JButton btnExcluir = new JButton("Excluir chamado");
            JButton btnUsuarios = new JButton("Gerenciar usuários");
            btnEditar.addActionListener(e -> editar());
            btnExcluir.addActionListener(e -> excluir());
            btnUsuarios.addActionListener(e -> {
                new UsuariosDialog(this, logado, usuarioService).setVisible(true);
                carregarCombosFiltro();
                pesquisar();
            });
            esquerda.add(btnEditar);
            esquerda.add(btnExcluir);
            esquerda.add(btnUsuarios);
        }

        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnSair = new JButton("Trocar usuário");
        btnAtualizar.addActionListener(e -> pesquisar());
        btnSair.addActionListener(e -> {
            dispose();
            telaLogin.setVisible(true);
        });
        direita.add(btnAtualizar);
        direita.add(btnSair);

        JPanel p = new JPanel(new BorderLayout());
        p.add(esquerda, BorderLayout.WEST);
        p.add(direita, BorderLayout.EAST);
        return p;
    }

    /** (Re)carrega as listas de usuários dos filtros, mantendo a seleção atual quando possível. */
    private void carregarCombosFiltro() {
        Usuario criadorSel = valor(cbCriador);
        Usuario atribuidoSel = valor(cbAtribuido);
        cbCriador.removeAllItems();
        cbAtribuido.removeAllItems();
        cbCriador.addItem(new Opcao<>("Todos", null));
        cbAtribuido.addItem(new Opcao<>("Todos", null));
        for (Usuario u : usuarioService.listar()) {
            Opcao<Usuario> op = new Opcao<>(u.toString(), u);
            cbCriador.addItem(op);
            cbAtribuido.addItem(op);
            if (u.equals(criadorSel)) cbCriador.setSelectedItem(op);
            if (u.equals(atribuidoSel)) cbAtribuido.setSelectedItem(op);
        }
    }

    private void pesquisar() {
        try {
            Situacao situacao = valor(cbSituacao);
            Usuario criador = valor(cbCriador);
            Usuario atribuido = valor(cbAtribuido);
            chamados = chamadoService.listar(situacao,
                    criador == null ? null : criador.getId(),
                    atribuido == null ? null : atribuido.getId());

            modelo.setRowCount(0);
            for (Chamado c : chamados) {
                modelo.addRow(new Object[]{
                        c.getId(),
                        c.getTitulo(),
                        c.getSituacao(),
                        c.getEtapa(),
                        c.getCriador().getNome(),
                        c.getAtribuido() == null ? "-" : c.getAtribuido().getNome(),
                        c.getDataCriacao().format(FORMATO_DATA)
                });
            }
            lblTotal.setText(" " + chamados.size() + " chamado(s) encontrado(s)");
        } catch (Exception e) {
            Telas.erro(this, e);
        }
    }

    private Chamado selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Telas.info(this, "Selecione um chamado na tabela.");
            return null;
        }
        Long id = (Long) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        return chamadoService.buscar(id);
    }

    private void novo() {
        if (ChamadoDialog.novo(this, logado, usuarioService, chamadoService)) pesquisar();
    }

    private void visualizar() {
        Chamado c = selecionado();
        if (c != null) ChamadoDialog.visualizar(this, c);
    }

    private void editar() {
        Chamado c = selecionado();
        if (c != null && ChamadoDialog.editar(this, logado, c, usuarioService, chamadoService)) pesquisar();
    }

    private void excluir() {
        Chamado c = selecionado();
        if (c == null) return;
        if (!Telas.confirmar(this, "Excluir o chamado nº " + c.getId() + " - \"" + c.getTitulo() + "\"?")) return;
        try {
            chamadoService.excluir(logado, c.getId());
            pesquisar();
        } catch (Exception e) {
            Telas.erro(this, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T valor(JComboBox<Opcao<T>> combo) {
        Object sel = combo.getSelectedItem();
        return sel == null ? null : ((Opcao<T>) sel).valor();
    }
}
