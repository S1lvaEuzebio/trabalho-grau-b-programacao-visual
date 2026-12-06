package br.edu.chamados.config;

import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Perfil;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.repository.ChamadoRepository;
import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cria usuários de exemplo (um por função) e alguns chamados na primeira execução,
 * para o sistema já abrir com dados para demonstrar.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final UsuarioService usuarioService;
    private final ChamadoService chamadoService;
    private final ChamadoRepository chamadoRepository;

    public DadosIniciais(UsuarioService usuarioService, ChamadoService chamadoService,
                         ChamadoRepository chamadoRepository) {
        this.usuarioService = usuarioService;
        this.chamadoService = chamadoService;
        this.chamadoRepository = chamadoRepository;
    }

    @Override
    public void run(String... args) {
        Usuario admin = usuarioService.criarSeNaoExistir("Administrador", "admin", "admin", Perfil.ADMINISTRADOR, Funcao.ANALISTA);
        Usuario operador = usuarioService.criarSeNaoExistir("Operador", "operador", "operador", Perfil.OPERADOR, Funcao.CLIENTE);
        Usuario cliente = usuarioService.criarSeNaoExistir("Carla Cliente", "cliente", "123", Perfil.OPERADOR, Funcao.CLIENTE);
        usuarioService.criarSeNaoExistir("Ana Analista", "analista", "123", Perfil.OPERADOR, Funcao.ANALISTA);
        usuarioService.criarSeNaoExistir("Diego Dev", "dev", "123", Perfil.OPERADOR, Funcao.DESENVOLVEDOR);
        usuarioService.criarSeNaoExistir("Tiago Testador", "testador", "123", Perfil.OPERADOR, Funcao.TESTADOR);

        if (chamadoRepository.count() == 0) {
            chamadoService.criar(operador, "Erro ao emitir nota fiscal",
                    "Ao clicar em 'Emitir', o sistema mostra uma tela em branco.", cliente.getId());
            chamadoService.criar(admin, "Novo relatório de vendas mensal",
                    "Precisamos de um relatório com o total de vendas por vendedor.", operador.getId());
            log.info("Dados de exemplo criados. Logins: admin/admin e operador/operador");
        }
    }
}
