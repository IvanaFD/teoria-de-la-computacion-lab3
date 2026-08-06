import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/** Ventana con el árbol dibujado y navegación entre las expresiones del archivo. */
public class VentanaArbol extends JFrame {

    private final List<Resultado> resultados;
    private final VistaArbol vista = new VistaArbol();
    private final JLabel encabezado = new JLabel("", SwingConstants.CENTER);
    private final JCheckBox expandir = new JCheckBox("Expandir + y ?", true);
    private final JButton anterior = new JButton("< Anterior");
    private final JButton siguiente = new JButton("Siguiente >");

    private int indice = 0;

    public VentanaArbol(List<Resultado> resultados) {
        super("Laboratorio 3 — Árbol sintáctico de expresiones regulares");
        this.resultados = resultados;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        encabezado.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        encabezado.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        encabezado.setOpaque(true);
        encabezado.setBackground(new Color(245, 245, 248));
        add(encabezado, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(vista);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        add(construirControles(), BorderLayout.SOUTH);

        mostrar(0);
        setSize(1000, 680);
        setLocationRelativeTo(null);
    }

    private JPanel construirControles() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));

        anterior.addActionListener(e -> mostrar(indice - 1));
        siguiente.addActionListener(e -> mostrar(indice + 1));
        expandir.addActionListener(e -> mostrar(indice));

        JButton png = new JButton("Guardar PNG");
        png.addActionListener(e -> guardarPng());

        panel.add(anterior);
        panel.add(siguiente);
        panel.add(expandir);
        panel.add(png);
        return panel;
    }

    private void mostrar(int nuevoIndice) {
        indice = Math.max(0, Math.min(nuevoIndice, resultados.size() - 1));
        Resultado r = resultados.get(indice);
        Nodo arbol = expandir.isSelected() ? r.arbolExpandido : r.arbolDirecto;

        encabezado.setText("<html><div style='text-align:center'>"
                + "<b>Expresión " + r.numero + " de " + resultados.size() + ":</b> "
                + escapar(r.expresion)
                + " &nbsp;&nbsp;|&nbsp;&nbsp; <b>Postfija:</b> " + escapar(r.postfija)
                + "<br><span style='color:#666'>" + arbol.cantidadNodos() + " nodos, altura "
                + arbol.altura() + (expandir.isSelected() ? " (con + y ? expandidos)" : " (sin expandir)")
                + "</span></div></html>");

        vista.setArbol(arbol);
        anterior.setEnabled(indice > 0);
        siguiente.setEnabled(indice < resultados.size() - 1);
    }

    private void guardarPng() {
        Resultado r = resultados.get(indice);
        String sufijo = expandir.isSelected() ? "expandido" : "directo";
        File destino = new File("arboles/arbol_" + r.numero + "_" + sufijo + ".png");
        try {
            vista.guardarPng(destino);
            JOptionPane.showMessageDialog(this, "Guardado en " + destino.getPath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
