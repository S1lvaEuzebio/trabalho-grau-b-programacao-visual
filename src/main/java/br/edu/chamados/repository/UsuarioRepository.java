package br.edu.chamados.repository;

import br.edu.chamados.model.Funcao;
import br.edu.chamados.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);

    List<Usuario> findByFuncaoOrderByNome(Funcao funcao);

    List<Usuario> findAllByOrderByNome();
}
