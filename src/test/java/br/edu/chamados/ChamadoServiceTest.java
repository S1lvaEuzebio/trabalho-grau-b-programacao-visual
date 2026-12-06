package br.edu.chamados;

import br.edu.chamados.model.*;
import br.edu.chamados.repository.UsuarioRepository;
import br.edu.chamados.service.ChamadoService;
import br.edu.chamados.service.RegraNegocioException;
import br.edu.chamados.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/** Os dados iniciais (DadosIniciais) já criam admin, operador, cliente, analista, dev e testador. */
@SpringBootTest
class ChamadoServiceTest {

    @Autowired ChamadoService chamadoService;
    @Autowired UsuarioService usuarioService;
    @Autowired UsuarioRepository usuarioRepository;

    private Usuario u(String login) {
        return usuarioRepository.findByLogin(login).orElseThrow();
    }

    @Test
    void loginValidaSenha() {
        assertTrue(usuarioService.autenticar("admin", "admin").isPresent());
        assertTrue(usuarioService.autenticar("admin", "errada").isEmpty());
    }

    @Test
    void operadorCriaMasNaoAltera() {
        Chamado c = chamadoService.criar(u("operador"), "Impressora", "não imprime", u("cliente").getId());
        assertEquals(Situacao.ABERTO, c.getSituacao());
        assertEquals(Funcao.CLIENTE, c.getEtapa());

        assertThrows(RegraNegocioException.class, () -> chamadoService.alterar(u("operador"), c.getId(),
                "x", "y", Situacao.EM_ANDAMENTO, Funcao.ANALISTA, u("analista").getId()));
        assertThrows(RegraNegocioException.class, () -> chamadoService.excluir(u("operador"), c.getId()));
    }

    @Test
    void fluxoCompletoEFiltros() {
        Usuario admin = u("admin");
        Chamado c = chamadoService.criar(admin, "Tela lenta", "", u("cliente").getId());

        Funcao etapa = Funcao.CLIENTE;
        String[] logins = {"analista", "dev", "testador", "cliente"};
        for (String login : logins) {
            etapa = etapa.proxima();
            chamadoService.alterar(admin, c.getId(), c.getTitulo(), "", Situacao.EM_ANDAMENTO, etapa, u(login).getId());
            assertEquals(login, chamadoService.buscar(c.getId()).getAtribuido().getLogin());
        }
        assertEquals(Funcao.CLIENTE, etapa);

        // atribuir a alguém de função diferente da etapa é proibido
        assertThrows(RegraNegocioException.class, () -> chamadoService.alterar(admin, c.getId(), "t", "",
                Situacao.EM_ANDAMENTO, Funcao.ANALISTA, u("dev").getId()));

        assertTrue(chamadoService.listar(null, admin.getId(), null).stream().anyMatch(x -> x.getId().equals(c.getId())));
        assertTrue(chamadoService.listar(Situacao.FECHADO, null, null).stream().noneMatch(x -> x.getId().equals(c.getId())));
        assertTrue(chamadoService.listar(null, null, u("cliente").getId()).stream().anyMatch(x -> x.getId().equals(c.getId())));
    }

    @Test
    void naoExcluiUsuarioComChamados() {
        assertThrows(RegraNegocioException.class, () -> usuarioService.excluir(u("admin"), u("cliente").getId()));
        Usuario novo = usuarioService.salvar(u("admin"), null, "Fulano", "fulano", "1", Perfil.OPERADOR, Funcao.DESENVOLVEDOR);
        usuarioService.excluir(u("admin"), novo.getId());
        assertTrue(usuarioRepository.findByLogin("fulano").isEmpty());
    }
}
