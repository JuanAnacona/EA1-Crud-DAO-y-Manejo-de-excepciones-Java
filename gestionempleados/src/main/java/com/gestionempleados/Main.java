package com.gestionempleados;

import javax.swing.*;
import com.gestionempleados.vista.FrmFuncionario;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
            new FrmFuncionario().setVisible(true);
        });
    }
}
