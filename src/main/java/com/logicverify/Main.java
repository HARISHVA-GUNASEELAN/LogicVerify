
package com.logicverify;

import com.logicverify.ui.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                System.err.println(
                    "Unable to load system look and feel"
                );
            }

            MainFrame frame = new MainFrame();

            frame.setVisible(true);
        });
    }
}
