package br.edu.chamados;

import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.UsuarioService;
import br.edu.chamados.ui.LoginFrame;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Ponto de entrada. Sobe o contexto Spring (JPA + H2) sem servidor web
 * e abre a tela de login em Swing.
 */
@SpringBootApplication
public class SistemaChamadosApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = new SpringApplicationBuilder(SistemaChamadosApplication.class)
                .headless(false)
                .web(WebApplicationType.NONE)
                .run(args);

        UsuarioService usuarioService = ctx.getBean(UsuarioService.class);
        ChamadoService chamadoService = ctx.getBean(ChamadoService.class);

        SwingUtilities.invokeLater(() -> {
            aplicarVisual();
            new LoginFrame(usuarioService, chamadoService).setVisible(true);
        });
    }

    private static void aplicarVisual() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // mantém o visual padrão
        }
    }
}
