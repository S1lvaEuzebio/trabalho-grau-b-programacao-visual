package br.edu.chamados.model;

/** Perfil de acesso do usuário ao sistema. */
public enum Perfil {
    OPERADOR("Operador"),
    ADMINISTRADOR("Administrador");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
