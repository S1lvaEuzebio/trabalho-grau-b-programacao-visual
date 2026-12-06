package br.edu.chamados.repository;

import br.edu.chamados.model.Chamado;
import br.edu.chamados.model.Situacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    /**
     * Busca com filtros opcionais: parâmetro nulo = "não filtrar" por ele.
     */
    @Query("""
            select c from Chamado c
              left join c.criador cr
              left join c.atribuido at
             where (:situacao is null or c.situacao = :situacao)
               and (:criadorId is null or cr.id = :criadorId)
               and (:atribuidoId is null or at.id = :atribuidoId)
             order by c.id desc
            """)
    List<Chamado> filtrar(@Param("situacao") Situacao situacao,
                          @Param("criadorId") Long criadorId,
                          @Param("atribuidoId") Long atribuidoId);

    boolean existsByCriadorIdOrAtribuidoId(Long criadorId, Long atribuidoId);
}
