package com.mycompany.veterinaria;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Colores, fuentes y componentes visuales compartidos por todas las pantallas. */
final class Estilo {

    static final Color VERDE_OSCURO = new Color(35, 75, 65);
    static final Color VERDE = new Color(35, 120, 85);
    static final Color VERDE_CLARO = new Color(228, 240, 233);
    static final Color FONDO = new Color(245, 247, 246);
    static final Color TEXTO = new Color(38, 50, 44);
    static final Color SECUNDARIO = new Color(90, 102, 96);
    static final Color LINEA = new Color(217, 225, 220);
    static final Color ROJO = new Color(150, 60, 60);

    private Estilo() {
    }

    static Font fuente(int estilo, int tamano) {
        return new Font(Font.SANS_SERIF, estilo, tamano);
    }

    static JLabel etiqueta(String texto, int estilo, int tamano, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(fuente(estilo, tamano));
        etiqueta.setForeground(color);
        return etiqueta;
    }

    static JButton botonPrincipal(String texto) {
        return new BotonPlano(texto, VERDE, Color.WHITE);
    }

    static JButton botonSecundario(String texto) {
        return new BotonPlano(texto, VERDE_CLARO, VERDE_OSCURO);
    }

    static JButton boton(String texto, Color fondo, Color letra) {
        return new BotonPlano(texto, fondo, letra);
    }

    static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    static JTable tabla(DefaultTableModel modelo, int... anchos) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(LINEA);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tabla.getTableHeader().setDefaultRenderer(new Celda(true));
        tabla.setDefaultRenderer(Object.class, new Celda(false));
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        return tabla;
    }

    /** Celda con filas alternas; si el texto no cabe, se muestra completo al pasar el cursor. */
    private static final class Celda extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final boolean encabezado;

        Celda(boolean encabezado) {
            this.encabezado = encabezado;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
            setBorder(new EmptyBorder(0, 10, 0, 8));
            setFont(fuente(encabezado ? Font.BOLD : Font.PLAIN, 12));
            setForeground(encabezado ? VERDE_OSCURO : TEXTO);
            setToolTipText(valor == null ? null : valor.toString());
            if (encabezado) {
                setBackground(VERDE_CLARO);
            } else if (seleccionada) {
                setBackground(new Color(188, 222, 203));
            } else {
                setBackground(fila % 2 == 0 ? Color.WHITE : new Color(248, 250, 249));
            }
            return this;
        }
    }

    /** Botón con fondo propio, para que se vea igual con cualquier apariencia de Swing. */
    private static final class BotonPlano extends JButton {

        private static final long serialVersionUID = 1L;

        BotonPlano(String texto, Color fondo, Color letra) {
            super(texto);
            setBackground(fondo);
            setForeground(letra);
            setFont(fuente(Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = getBackground();
            g2.setColor(getModel().isPressed() || getModel().isRollover() || isFocusOwner()
                    ? mezclar(color) : color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color mezclar(Color c) {
            return new Color((int) (c.getRed() * 0.88), (int) (c.getGreen() * 0.88), (int) (c.getBlue() * 0.88));
        }
    }
}
