package prototipo.kiosco;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

public class PanelMenuEncargado extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NavegadorPantallas navegador;
    private final List<LocalDate> fechasCierrePendientes = new ArrayList<>();
    private final IconoCampanita iconoCampanita = new IconoCampanita();
    private final JButton btnNotificaciones;
    private final JPopupMenu popNotificaciones = new JPopupMenu();

    public PanelMenuEncargado(NavegadorPantallas navegador) {
        this.navegador = navegador;
        setLayout(new BorderLayout(0, 24));
        EstilosUI.aplicarMargenGeneral(this);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JLabel titulo = new JLabel("Menú Principal - Encargado", SwingConstants.CENTER);
        titulo.setFont(EstilosUI.fuenteTitulo());
        encabezado.add(titulo, BorderLayout.CENTER);

        btnNotificaciones = new JButton(iconoCampanita);
        btnNotificaciones.setFocusPainted(false);
        btnNotificaciones.setContentAreaFilled(false);
        btnNotificaciones.setBorderPainted(false);
        btnNotificaciones.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnNotificaciones.addActionListener(e -> mostrarNotificaciones());
        encabezado.add(btnNotificaciones, BorderLayout.EAST);
        // Espacio del mismo ancho a la izquierda para que el título quede centrado.
        encabezado.add(Box.createRigidArea(btnNotificaciones.getPreferredSize()), BorderLayout.WEST);

        add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(3, 1, 0, 16));
        centro.setOpaque(false);

        JButton btnApertura = EstilosUI.crearBotonPrincipal("Aprobar/Rechazar apertura de cuenta corriente");
        btnApertura.addActionListener(e -> navegador.mostrarPantalla(VentanaPrincipalEncargado.APERTURA_CUENTA));

        JButton btnConsumo = EstilosUI.crearBotonPrincipal("Registrar consumo personal");
        btnConsumo.addActionListener(e -> navegador.mostrarPantalla(VentanaPrincipalEncargado.CONSUMO_PERSONAL));

        JButton btnConsulta = EstilosUI.crearBotonPrincipal("Consultar productos consumidos y vencidos");
        btnConsulta.addActionListener(e -> navegador.mostrarPantalla(VentanaPrincipalEncargado.CONSULTA_PRODUCTOS));

        centro.add(btnApertura);
        centro.add(btnConsumo);
        centro.add(btnConsulta);

        add(centro, BorderLayout.CENTER);

        JLabel lblAyudaCierre = new JLabel(
            "El cierre de caja de cada jornada se avisa en la campanita a partir de las 23:00 hs.",
            SwingConstants.CENTER);
        lblAyudaCierre.setFont(EstilosUI.fuenteNormal());
        add(lblAyudaCierre, BorderLayout.SOUTH);

        actualizarContadorNotificaciones();
    }

    /**
     * Agrega el aviso de que el cierre de caja de esa jornada está disponible
     * y actualiza el número de la campanita.
     */
    public void presentarNotificacionCierreCaja(LocalDate fechaCierre) {
        if (!fechasCierrePendientes.contains(fechaCierre)) {
            fechasCierrePendientes.add(fechaCierre);
            actualizarContadorNotificaciones();
        }
    }

    private void mostrarNotificaciones() {
        popNotificaciones.removeAll();

        if (fechasCierrePendientes.isEmpty()) {
            JMenuItem itmSinNotificaciones = new JMenuItem("No hay notificaciones nuevas");
            itmSinNotificaciones.setEnabled(false);
            popNotificaciones.add(itmSinNotificaciones);
        } else {
            for (LocalDate fechaCierre : fechasCierrePendientes) {
                JMenuItem itmNotificacionCierreCaja = new JMenuItem(
                    "Cierre de caja del " + fechaCierre.format(FORMATO_FECHA) + " disponible");
                itmNotificacionCierreCaja.setFont(EstilosUI.fuenteNormal());
                itmNotificacionCierreCaja.addActionListener(e -> seleccionarNotificacionCierreCaja(fechaCierre));
                popNotificaciones.add(itmNotificacionCierreCaja);
            }
        }

        popNotificaciones.pack();
        int x = btnNotificaciones.getWidth() - popNotificaciones.getPreferredSize().width;
        popNotificaciones.show(btnNotificaciones, x, btnNotificaciones.getHeight());
    }

    /**
     * El Encargado elige la notificación: se consulta el cierre de esa jornada.
     */
    private void seleccionarNotificacionCierreCaja(LocalDate fechaCierre) {
        fechasCierrePendientes.remove(fechaCierre);
        actualizarContadorNotificaciones();
        navegador.mostrarCierreDeCaja(fechaCierre);
    }

    private void actualizarContadorNotificaciones() {
        int cantidad = fechasCierrePendientes.size();
        iconoCampanita.setCantidad(cantidad);
        btnNotificaciones.setToolTipText(cantidad == 0
            ? "Notificaciones: no hay nuevas"
            : "Notificaciones: " + cantidad + " nueva(s)");
        btnNotificaciones.repaint();
    }

    /**
     * Ícono de campanita dibujado con Java2D (no requiere imágenes externas)
     * con un círculo rojo que muestra la cantidad de notificaciones nuevas.
     */
    private static final class IconoCampanita implements Icon {

        private static final int ANCHO = 44;
        private static final int ALTO = 40;
        private static final Color COLOR_AVISO = new Color(200, 40, 40);

        private int cantidad;

        void setCantidad(int cantidad) {
            this.cantidad = cantidad;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);

            g2.setColor(EstilosUI.COLOR_PRIMARIO);
            Path2D campana = new Path2D.Double();
            campana.moveTo(6, 30);
            campana.curveTo(9, 27, 9, 22, 9, 18);
            campana.curveTo(9, 12, 13, 8, 18, 8);
            campana.curveTo(23, 8, 27, 12, 27, 18);
            campana.curveTo(27, 22, 27, 27, 30, 30);
            campana.closePath();
            g2.fill(campana);
            g2.fillRoundRect(5, 29, 26, 4, 3, 3);
            g2.fillOval(15, 33, 6, 6);
            g2.fillOval(16, 4, 4, 5);

            if (cantidad > 0) {
                String texto = cantidad > 9 ? "9+" : String.valueOf(cantidad);
                g2.setColor(COLOR_AVISO);
                g2.fillOval(24, 0, 19, 19);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                int tx = 24 + (19 - fm.stringWidth(texto)) / 2;
                int ty = (19 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(texto, tx, ty);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return ANCHO;
        }

        @Override
        public int getIconHeight() {
            return ALTO;
        }
    }
}
