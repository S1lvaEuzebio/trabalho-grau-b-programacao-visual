package br.edu.chamados.service;

/** Erro de validação/regra de negócio, com mensagem pronta para mostrar ao usuário. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
