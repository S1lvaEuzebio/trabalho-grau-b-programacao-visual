package br.edu.chamados.service;

import br.edu.chamados.model.Chamado;
import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Situacao;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.repository.ChamadoRepository;
import br.edu.chamados.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final UsuarioRepository usuarioRepository;

    public ChamadoService(ChamadoRepository chamadoRepository, UsuarioRepository usuarioRepository) {
        this.chamadoRepository = chamadoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Lista todos os chamados aplicando os filtros informados (nulo = sem filtro). */
    @Transactional(readOnly = true)
    public List<Chamado> listar(Situacao situacao, Long criadorId, Long atribuidoId) {
        return chamadoRepository.filtrar(situacao, criadorId, atribuidoId);
    }

    @Transactional(readOnly = true)
    public Chamado buscar(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Chamado não encontrado."));
    }

    /**
     * Abre um chamado. Operadores e administradores podem criar.
     * O chamado nasce na etapa CLIENTE, atribuído ao cliente solicitante.
     */
    @Transactional
    public Chamado criar(Usuario logado, String titulo, String descricao, Long clienteId) {
        if (logado == null) throw new RegraNegocioException("Usuário não autenticado.");
        validarTexto(titulo);

        Usuario cliente = buscarUsuario(clienteId, "Selecione o cliente solicitante.");
        if (cliente.getFuncao() != Funcao.CLIENTE) {
            throw new RegraNegocioException("O chamado deve ser aberto para um usuário com função Cliente.");
        }

        Chamado c = new Chamado();
        c.setTitulo(titulo.trim());
        c.setDescricao(descricao == null ? "" : descricao.trim());
        c.setSituacao(Situacao.ABERTO);
        c.setEtapa(Funcao.CLIENTE);
        c.setCriador(usuarioRepository.getReferenceById(logado.getId()));
        c.setAtribuido(cliente);
        return chamadoRepository.save(c);
    }

    /**
     * Altera um chamado (somente administrador): título, descrição, situação,
     * etapa do fluxo e usuário atribuído. O atribuído precisa ter a função da etapa.
     */
    @Transactional
    public Chamado alterar(Usuario logado, Long id, String titulo, String descricao,
                           Situacao situacao, Funcao etapa, Long atribuidoId) {
        UsuarioService.exigirAdministrador(logado);
        validarTexto(titulo);
        if (situacao == null) throw new RegraNegocioException("Selecione a situação.");
        if (etapa == null) throw new RegraNegocioException("Etapa inválida.");

        Usuario atribuido = buscarUsuario(atribuidoId, "Selecione o usuário atribuído.");
        if (atribuido.getFuncao() != etapa) {
            throw new RegraNegocioException("Na etapa " + etapa + " o chamado deve ser atribuído a um usuário com função "
                    + etapa + ".");
        }

        Chamado c = buscar(id);
        c.setTitulo(titulo.trim());
        c.setDescricao(descricao == null ? "" : descricao.trim());
        c.setSituacao(situacao);
        c.setEtapa(etapa);
        c.setAtribuido(atribuido);
        return chamadoRepository.save(c);
    }

    @Transactional
    public void excluir(Usuario logado, Long id) {
        UsuarioService.exigirAdministrador(logado);
        if (!chamadoRepository.existsById(id)) throw new RegraNegocioException("Chamado não encontrado.");
        chamadoRepository.deleteById(id);
    }

    /** Situação sugerida quando o chamado entra em uma etapa do fluxo. */
    public static Situacao situacaoSugerida(Funcao etapa, boolean voltandoAoCliente) {
        if (etapa == Funcao.CLIENTE) {
            return voltandoAoCliente ? Situacao.AGUARDANDO_CLIENTE : Situacao.ABERTO;
        }
        return Situacao.EM_ANDAMENTO;
    }

    private Usuario buscarUsuario(Long id, String mensagemSeNulo) {
        if (id == null) throw new RegraNegocioException(mensagemSeNulo);
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
    }

    private static void validarTexto(String titulo) {
        if (titulo == null || titulo.isBlank()) throw new RegraNegocioException("Informe o título do chamado.");
        if (titulo.trim().length() > 150) throw new RegraNegocioException("O título pode ter no máximo 150 caracteres.");
    }
}
