package br.edu.chamados.model;

/**
 * Função do usuário no fluxo de atendimento. Também é usada como "etapa" do chamado:
 * o chamado percorre CLIENTE -> ANALISTA -> DESENVOLVEDOR -> TESTADOR -> CLIENTE.
 */
public enum Funcao {
    CLIENTE("Cliente"),
    ANALISTA("Analista"),
    DESENVOLVEDOR("Desenvolvedor"),
    TESTADOR("Testador");

    private final String descricao;

    Funcao(String descricao) {
        this.descricao = descricao;
    }

    /** Próxima etapa do fluxo (depois do testador volta para o cliente). */
    public Funcao proxima() {
        return switch (this) {
            case CLIENTE -> ANALISTA;
            case ANALISTA -> DESENVOLVEDOR;
            case DESENVOLVEDOR -> TESTADOR;
            case TESTADOR -> CLIENTE;
        };
    }

    @Override
    public String toString() {
        return descricao;
    }
}
