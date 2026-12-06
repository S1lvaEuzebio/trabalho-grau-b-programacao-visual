package br.edu.chamados.model;

/** Situação (status) do chamado. */
public enum Situacao {
    ABERTO("Aberto"),
    EM_ANDAMENTO("Em andamento"),
    AGUARDANDO_CLIENTE("Aguardando validação do cliente"),
    FECHADO("Fechado");

    private final String descricao;

    Situacao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
