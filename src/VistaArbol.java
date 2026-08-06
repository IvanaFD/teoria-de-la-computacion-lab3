import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/**
 * Componente Swing que dibuja el árbol sintáctico.
 *
 * Posicionamiento: la profundidad del nodo define la coordenada Y; las hojas
 * ocupan columnas consecutivas de izquierda a derecha y cada nodo interno se
 * centra sobre sus hijos.
 */
public class VistaArbol extends JPanel {

    private static final int RADIO = 20;
    private static final int SEPARACION_X = 58;
    private static final int SEPARACION_Y = 78;
    private static final int MARGEN = 45;

    private static final Color COLOR_FONDO = Color.WHITE;
    private static final Color COLOR_ARISTA = new Color(120, 120, 130);
    private static final Color COLOR_OPERADOR = new Color(255, 214, 130);
    private static final Color COLOR_HOJA = new Color(168, 216, 255);
    private static final Color COLOR_EPSILON = new Color(200, 190, 235);
    private static final Color COLOR_BORDE = new Color(70, 70, 80);

    private final Map<Nodo, Point> posiciones = new HashMap<>();
    private Nodo raiz;
    private int xLibre;
    private Dimension tamano = new Dimension(400, 200);

    public VistaArbol() {
        setBackground(COLOR_FONDO);
    }

    public void setArbol(Nodo raiz) {
        this.raiz = raiz;
        calcularPosiciones();
        revalidate();
        repaint();
    }

    private void calcularPosiciones() {
        posiciones.clear();
        xLibre = MARGEN;
        if (raiz == null) {
            tamano = new Dimension(400, 200);
            return;
        }
        ubicar(raiz, 0);
        int ancho = xLibre + MARGEN;
        int alto = MARGEN * 2 + (raiz.altura() - 1) * SEPARACION_Y + RADIO * 2;
        tamano = new Dimension(Math.max(ancho, 400), Math.max(alto, 200));
    }

    private int ubicar(Nodo nodo, int profundidad) {
        int x;
        if (nodo.esHoja()) {
            x = xLibre;
            xLibre += SEPARACION_X;
        } else if (nodo.esUnario()) {
            x = ubicar(nodo.izquierdo, profundidad + 1);
        } else {
            int izq = ubicar(nodo.izquierdo, profundidad + 1);
            int der = ubicar(nodo.derecho, profundidad + 1);
            x = (izq + der) / 2;
        }
        posiciones.put(nodo, new Point(x, MARGEN + profundidad * SEPARACION_Y));
        return x;
    }

    @Override
    public Dimension getPreferredSize() {
        return tamano;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (raiz == null) {
            return;
        }
        dibujar((Graphics2D) g.create());
    }

    private void dibujar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        dibujarAristas(g, raiz);
        dibujarNodos(g, raiz);
        g.dispose();
    }

    private void dibujarAristas(Graphics2D g, Nodo nodo) {
        Point origen = posiciones.get(nodo);
        g.setColor(COLOR_ARISTA);
        g.setStroke(new BasicStroke(2f));
        for (Nodo hijo : ArbolSintactico.hijosDe(nodo)) {
            Point destino = posiciones.get(hijo);
            g.drawLine(origen.x, origen.y + RADIO, destino.x, destino.y - RADIO);
            dibujarAristas(g, hijo);
        }
    }

    private void dibujarNodos(Graphics2D g, Nodo nodo) {
        Point p = posiciones.get(nodo);

        g.setColor(colorDe(nodo));
        g.fillOval(p.x - RADIO, p.y - RADIO, RADIO * 2, RADIO * 2);
        g.setColor(COLOR_BORDE);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(p.x - RADIO, p.y - RADIO, RADIO * 2, RADIO * 2);

        FontMetrics fm = g.getFontMetrics();
        int anchoTexto = fm.stringWidth(nodo.valor);
        g.drawString(nodo.valor, p.x - anchoTexto / 2, p.y + fm.getAscent() / 2 - 2);

        for (Nodo hijo : ArbolSintactico.hijosDe(nodo)) {
            dibujarNodos(g, hijo);
        }
    }

    private Color colorDe(Nodo nodo) {
        if (nodo.valor.equals(ArbolSintactico.EPSILON)) {
            return COLOR_EPSILON;
        }
        return nodo.esHoja() ? COLOR_HOJA : COLOR_OPERADOR;
    }

    /** Renderiza el árbol fuera de pantalla y lo guarda como PNG. */
    public void guardarPng(File archivo) throws IOException {
        BufferedImage imagen = new BufferedImage(tamano.width, tamano.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setColor(COLOR_FONDO);
        g.fillRect(0, 0, tamano.width, tamano.height);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujarAristas(g, raiz);
        dibujarNodos(g, raiz);
        g.dispose();

        archivo.getParentFile().mkdirs();
        ImageIO.write(imagen, "png", archivo);
    }
}
