package br.edu.chamados.ui;

/**
 * Item de JComboBox com um rótulo e um valor (o valor pode ser nulo, ex.: "Todos").
 */
public record Opcao<T>(String rotulo, T valor) {

    @Override
    public String toString() {
        return rotulo;
    }
}
