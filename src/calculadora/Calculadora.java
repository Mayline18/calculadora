
package calculadora;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class Calculadora extends JFrame {
    private JTextField pantalla;
    private String operacion = "";
    private double resultado = 0;
    private boolean nuevaOperacion = true;
    private File bitacora = new File("bitacoraCalculadora.txt");

    public Calculadora() {
        setTitle("Calculadora JAVA");
        setSize(300, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pantalla = new JTextField("0");
        pantalla.setEditable(false);
        pantalla.setHorizontalAlignment(JTextField.RIGHT);
        add(pantalla, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(4, 4));
        String botones[] = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", "C", "=", "+"
        };

        for (String texto : botones) {
            JButton boton = new JButton(texto);
            boton.addActionListener(new AccionBoton());
            panel.add(boton);
        }
        add(panel, BorderLayout.CENTER);

        crearMenu();
        addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                Toolkit.getDefaultToolkit().beep();
            }
        });
        setFocusable(true);
    }

    private void crearMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuOpciones = new JMenu("Opciones");
        JMenuItem nuevo = new JMenuItem("Nuevo");
        JMenuItem historial = new JMenuItem("Historial");

        nuevo.addActionListener(e -> {
            pantalla.setText("0");
            operacion = "";
            resultado = 0;
            nuevaOperacion = true;
            guardarBitacora("Nuevo");
        });

        historial.addActionListener(e -> {
            JFrame ventanaHistorial = new JFrame("Historial de Operaciones");
            JTextArea area = new JTextArea();
            area.setEditable(false);
            try (BufferedReader reader = new BufferedReader(new FileReader(bitacora))) {
                area.read(reader, null);
            } catch (IOException ex) {
                area.setText("No se pudo leer la bitácora.");
            }
            ventanaHistorial.add(new JScrollPane(area));
            ventanaHistorial.setSize(300, 300);
            ventanaHistorial.setLocationRelativeTo(null);
            ventanaHistorial.setVisible(true);
        });

        menuOpciones.add(nuevo);
        menuOpciones.add(historial);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem manual = new JMenuItem("Manual de Usuario");
        manual.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, 
                "Usa los botones o el teclado para operar.\nPresiona 'Nuevo' para reiniciar.\nPresiona 'Historial' para ver operaciones pasadas.");
        });
        menuAyuda.add(manual);

        menuBar.add(menuOpciones);
        menuBar.add(menuAyuda);
        setJMenuBar(menuBar);
    }

    private class AccionBoton implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String comando = e.getActionCommand();
            Toolkit.getDefaultToolkit().beep();

            if ("0123456789".contains(comando)) {
                if (nuevaOperacion || pantalla.getText().equals("0")) {
                    pantalla.setText(comando);
                } else {
                    pantalla.setText(pantalla.getText() + comando);
                }
                nuevaOperacion = false;
            } else if ("+-*/".contains(comando)) {
                operacion = comando;
                resultado = Double.parseDouble(pantalla.getText());
                nuevaOperacion = true;
            } else if (comando.equals("=")) {
                double numero = Double.parseDouble(pantalla.getText());
                switch (operacion) {
                    case "+": resultado += numero; break;
                    case "-": resultado -= numero; break;
                    case "*": resultado *= numero; break;
                    case "/": resultado = (numero != 0) ? resultado / numero : 0; break;
                }
                pantalla.setText("" + resultado);
                guardarBitacora(resultado + " = " + pantalla.getText());
                nuevaOperacion = true;
            } else if (comando.equals("C")) {
                pantalla.setText("0");
                nuevaOperacion = true;
            }
        }
    }

    private void guardarBitacora(String texto) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(bitacora, true))) {
            writer.write(texto);
            writer.newLine();
        } catch (IOException ex) {
            System.out.println("Error al guardar bitácora: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculadora().setVisible(true));
    }
}
