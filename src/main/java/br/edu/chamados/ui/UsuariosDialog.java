package br.edu.chamados.ui;

import br.edu.chamados.model.Usuario;
import br.edu.chamados.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Cadastro de usuários (somente administrador): listar, criar, alterar e excluir. */
public class UsuariosDialog extends JDialog {

    private final Usuario logado;
    private final UsuarioService usuarioService;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nº", "Nome", "Login", "Perfil", "Função"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Usuario> usuarios;

    public UsuariosDialog(Window pai, Usuario logado, UsuarioService usuarioService) {
        super(pai, "Gerenciar usuários", ModalityType.APPLICATION_MODAL);
        this.logado = logado;
        this.usuarioService = usuarioService;

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editar();
            }
        });

        JButton btnNovo = new JButton("Novo");
        JButton btnEditar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnFechar = new JButton("Fechar");
        btnNovo.addActionListener(e -> {
            if (UsuarioFormDialog.abrir(this, logado, null, usuarioService)) carregar();
        });
        btnEditar.addActionListener(e -> editar());
        btnExcluir.addActionListener(e -> excluir());
        btnFechar.addActionListener(e -> dispose());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnNovo);
        botoes.add(btnEditar);
        botoes.add(btnExcluir);
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(botoes, BorderLayout.WEST);
        JPanel pFechar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pFechar.add(btnFechar);
        sul.add(pFechar, BorderLayout.EAST);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(sul, BorderLayout.SOUTH);
        setContentPane(conteudo);
        setSize(700, 400);
        setLocationRelativeTo(pai);

        carregar();
    }

    private void carregar() {
        usuarios = usuarioService.listar();
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), u.getFuncao()});
        }
    }

    private Usuario selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Telas.info(this, "Selecione um usuário na tabela.");
            return null;
        }
        return usuarios.get(linha);
    }

    private void editar() {
        Usuario u = selecionado();
        if (u != null && UsuarioFormDialog.abrir(this, logado, u, usuarioService)) carregar();
    }

    private void excluir() {
        Usuario u = selecionado();
        if (u == null) return;
        if (!Telas.confirmar(this, "Excluir o usuário " + u.getNome() + "?")) return;
        try {
            usuarioService.excluir(logado, u.getId());
            carregar();
        } catch (Exception e) {
            Telas.erro(this, e);
        }
    }
}
