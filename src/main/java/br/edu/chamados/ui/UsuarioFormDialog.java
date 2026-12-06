package br.edu.chamados.ui;

import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Perfil;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.service.UsuarioService;

import javax.swing.*;
import java.awt.*;

/** Formulário de criação/alteração de um usuário. */
public class UsuarioFormDialog extends JDialog {

    private final Usuario logado;
    private final Usuario usuario;
    private final UsuarioService usuarioService;

    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtLogin = new JTextField(25);
    private final JPasswordField txtSenha = new JPasswordField(25);
    private final JComboBox<Perfil> cbPerfil = new JComboBox<>(Perfil.values());
    private final JComboBox<Funcao> cbFuncao = new JComboBox<>(Funcao.values());

    private boolean salvo = false;

    /** Abre o formulário. usuario nulo = novo usuário. Retorna true se salvou. */
    public static boolean abrir(Window pai, Usuario logado, Usuario usuario, UsuarioService service) {
        UsuarioFormDialog d = new UsuarioFormDialog(pai, logado, usuario, service);
        d.setVisible(true);
        return d.salvo;
    }

    private UsuarioFormDialog(Window pai, Usuario logado, Usuario usuario, UsuarioService usuarioService) {
        super(pai, usuario == null ? "Novo usuário" : "Alterar usuário", ModalityType.APPLICATION_MODAL);
        this.logado = logado;
        this.usuario = usuario;
        this.usuarioService = usuarioService;

        JPanel form = new JPanel(new GridBagLayout());
        form.add(new JLabel("Nome:"), Telas.gbc(0, 0));
        form.add(txtNome, Telas.gbc(1, 0));
        form.add(new JLabel("Login:"), Telas.gbc(0, 1));
        form.add(txtLogin, Telas.gbc(1, 1));
        form.add(new JLabel("Senha:"), Telas.gbc(0, 2));
        form.add(txtSenha, Telas.gbc(1, 2));
        form.add(new JLabel("Perfil:"), Telas.gbc(0, 3));
        form.add(cbPerfil, Telas.gbc(1, 3));
        form.add(new JLabel("Função:"), Telas.gbc(0, 4));
        form.add(cbFuncao, Telas.gbc(1, 4));

        if (usuario != null) {
            txtNome.setText(usuario.getNome());
            txtLogin.setText(usuario.getLogin());
            cbPerfil.setSelectedItem(usuario.getPerfil());
            cbFuncao.setSelectedItem(usuario.getFuncao());
            JLabel dica = new JLabel("Deixe a senha em branco para manter a atual.");
            dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 11f));
            form.add(dica, Telas.gbc(1, 5));
        }

        JButton btnCancelar = new JButton("Cancelar");
        JButton btnSalvar = new JButton("Salvar");
        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvar());
        getRootPane().setDefaultButton(btnSalvar);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnCancelar);
        botoes.add(btnSalvar);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(form, BorderLayout.CENTER);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
        pack();
        setResizable(false);
        setLocationRelativeTo(pai);
    }

    private void salvar() {
        try {
            usuarioService.salvar(logado,
                    usuario == null ? null : usuario.getId(),
                    txtNome.getText(),
                    txtLogin.getText(),
                    new String(txtSenha.getPassword()),
                    (Perfil) cbPerfil.getSelectedItem(),
                    (Funcao) cbFuncao.getSelectedItem());
            salvo = true;
            dispose();
        } catch (Exception e) {
            Telas.erro(this, e);
        }
    }
}
