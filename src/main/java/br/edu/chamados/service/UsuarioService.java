package br.edu.chamados.service;

import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Perfil;
import br.edu.chamados.model.Usuario;
import br.edu.chamados.repository.ChamadoRepository;
import br.edu.chamados.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ChamadoRepository chamadoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, ChamadoRepository chamadoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.chamadoRepository = chamadoRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> autenticar(String login, String senha) {
        if (login == null || senha == null) return Optional.empty();
        return usuarioRepository.findByLogin(login.trim())
                .filter(u -> u.getSenhaHash().equals(hash(senha)));
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNome();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarPorFuncao(Funcao funcao) {
        return usuarioRepository.findByFuncaoOrderByNome(funcao);
    }

    /**
     * Cria (id nulo) ou altera um usuário. Na alteração, senha em branco mantém a senha atual.
     */
    @Transactional
    public Usuario salvar(Usuario logado, Long id, String nome, String login, String senha,
                          Perfil perfil, Funcao funcao) {
        exigirAdministrador(logado);

        nome = nome == null ? "" : nome.trim();
        login = login == null ? "" : login.trim();
        if (nome.isEmpty()) throw new RegraNegocioException("Informe o nome.");
        if (login.isEmpty()) throw new RegraNegocioException("Informe o login.");
        if (perfil == null) throw new RegraNegocioException("Selecione o perfil.");
        if (funcao == null) throw new RegraNegocioException("Selecione a função.");

        Usuario usuario;
        if (id == null) {
            if (senha == null || senha.isBlank()) throw new RegraNegocioException("Informe a senha.");
            if (usuarioRepository.existsByLogin(login)) throw new RegraNegocioException("Já existe um usuário com esse login.");
            usuario = new Usuario();
        } else {
            usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
            String loginFinal = login;
            usuarioRepository.findByLogin(login)
                    .filter(outro -> !outro.getId().equals(id))
                    .ifPresent(outro -> { throw new RegraNegocioException("Já existe um usuário com o login " + loginFinal + "."); });
            if (usuario.getId().equals(logado.getId()) && perfil != Perfil.ADMINISTRADOR) {
                throw new RegraNegocioException("Você não pode remover o seu próprio perfil de administrador.");
            }
        }

        usuario.setNome(nome);
        usuario.setLogin(login);
        usuario.setPerfil(perfil);
        usuario.setFuncao(funcao);
        if (senha != null && !senha.isBlank()) {
            usuario.setSenhaHash(hash(senha));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void excluir(Usuario logado, Long id) {
        exigirAdministrador(logado);
        if (id.equals(logado.getId())) {
            throw new RegraNegocioException("Você não pode excluir o próprio usuário.");
        }
        if (chamadoRepository.existsByCriadorIdOrAtribuidoId(id, id)) {
            throw new RegraNegocioException("Este usuário criou ou está atribuído a chamados e não pode ser excluído.\n"
                    + "Reatribua ou exclua esses chamados primeiro.");
        }
        usuarioRepository.deleteById(id);
    }

    /** Usado pelo carregador de dados iniciais. */
    @Transactional
    public Usuario criarSeNaoExistir(String nome, String login, String senha, Perfil perfil, Funcao funcao) {
        return usuarioRepository.findByLogin(login)
                .orElseGet(() -> usuarioRepository.save(new Usuario(nome, login, hash(senha), perfil, funcao)));
    }

    static void exigirAdministrador(Usuario logado) {
        if (logado == null || !logado.isAdministrador()) {
            throw new RegraNegocioException("Apenas administradores podem realizar esta operação.");
        }
    }

    static String hash(String senha) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(senha.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
