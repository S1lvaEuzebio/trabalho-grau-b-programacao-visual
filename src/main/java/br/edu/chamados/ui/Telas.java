package br.edu.chamados.ui;

import br.edu.chamados.service.RegraNegocioException;

import javax.swing.*;
import java.awt.*;

/** Utilidades comuns das telas Swing. */
final class Telas {

    private Telas() {
    }

    static void erro(Component pai, Exception e) {
        String msg = e instanceof RegraNegocioException
                ? e.getMessage()
                : "Erro inesperado: " + e.getMessage();
        JOptionPane.showMessageDialog(pai, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    static void info(Component pai, String msg) {
        JOptionPane.showMessageDialog(pai, msg, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmar(Component pai, String msg) {
        return JOptionPane.showConfirmDialog(pai, msg, "Confirmação",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Monta um formulário de duas colunas (rótulo | campo) com GridBagLayout. */
    static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = x;
        g.gridy = y;
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = x == 0 ? GridBagConstraints.NONE : GridBagConstraints.HORIZONTAL;
        g.weightx = x == 0 ? 0 : 1;
        return g;
    }
}
