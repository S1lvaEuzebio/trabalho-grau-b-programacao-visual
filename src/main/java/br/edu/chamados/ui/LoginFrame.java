package br.edu.chamados.ui;

import br.edu.chamados.model.Usuario;
import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.UsuarioService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

/** Tela de login. */
public class LoginFrame extends JFrame {

    private final UsuarioService usuarioService;
    private final ChamadoService chamadoService;

    private final JTextField txtLogin = new JTextField(18);
    private final JPasswordField txtSenha = new JPasswordField(18);

    public LoginFrame(UsuarioService usuarioService, ChamadoService chamadoService) {
        super("Sistema de Chamados - Login");
        this.usuarioService = usuarioService;
        this.chamadoService = chamadoService;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JLabel titulo = new JLabel("Sistema de Chamados", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JPanel form = new JPanel(new GridBagLayout());
        form.add(new JLabel("Login:"), Telas.gbc(0, 0));
        form.add(txtLogin, Telas.gbc(1, 0));
        form.add(new JLabel("Senha:"), Telas.gbc(0, 1));
        form.add(txtSenha, Telas.gbc(1, 1));

        JButton btnEntrar = new JButton("Entrar");
        JButton btnSair = new JButton("Sair");
        btnEntrar.addActionListener(e -> entrar());
        btnSair.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnEntrar);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnSair);
        botoes.add(btnEntrar);

        JLabel dica = new JLabel("Exemplo: admin/admin ou operador/operador", SwingConstants.CENTER);
        dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 11f));

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        conteudo.add(titulo, BorderLayout.NORTH);
        conteudo.add(form, BorderLayout.CENTER);
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(dica, BorderLayout.NORTH);
        sul.add(botoes, BorderLayout.SOUTH);
        conteudo.add(sul, BorderLayout.SOUTH);

        setContentPane(conteudo);
        pack();
        setLocationRelativeTo(null);
    }

    private void entrar() {
        Optional<Usuario> usuario = usuarioService.autenticar(txtLogin.getText(), new String(txtSenha.getPassword()));
        if (usuario.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Login ou senha inválidos.", "Erro", JOptionPane.ERROR_MESSAGE);
            txtSenha.setText("");
            txtSenha.requestFocusInWindow();
            return;
        }
        new PrincipalFrame(usuario.get(), usuarioService, chamadoService, this).setVisible(true);
        txtSenha.setText("");
        setVisible(false);
    }
}
