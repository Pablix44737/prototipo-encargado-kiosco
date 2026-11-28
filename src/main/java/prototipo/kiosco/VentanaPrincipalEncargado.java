package prototipo.kiosco;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Ventana principal del prototipo. Usa CardLayout para la navegación simple.
 */
public class VentanaPrincipalEncargado extends JFrame implements NavegadorPantallas {

    public static final String MENU_PRINCIPAL = "menu_principal";
    public static final String APERTURA_CUENTA = "apertura_cuenta";
    public static final String CONSUMO_PERSONAL = "consumo_personal";
    public static final String CIERRE_CAJA = "cierre_caja";
    public static final String CONSULTA_PRODUCTOS = "consulta_productos";

    /** Fin de la jornada: evento temporal de la Tarea 2 (23:00 hs). */
    public static final LocalTime HORA_DE_CIERRE = LocalTime.of(23, 0);

    /**
     * Cada cuánto se revisa si ya pasó la hora de cierre. Se revisa periódicamente
     * (en vez de programar un único disparo) para que el aviso llegue aunque la
     * notebook haya estado suspendida a las 23:00 hs.
     */
    private static final int INTERVALO_REVISION_MS = 30_000;

    private final CardLayout cardLayout;
    private final JPanel contenedorPantallas;

    private PanelMenuPrincipal panelMenuPrincipal;
    private PanelCierreCaja panelCierreCaja;
    private LocalDate fechaUltimoCierreNotificado;

    public VentanaPrincipalEncargado() {
        super("Prototipo Encargado - Kiosco San Antonio");
        this.cardLayout = new CardLayout();
        this.contenedorPantallas = new JPanel(cardLayout);

        inicializarVentana();
        inicializarPantallas();
        programarCierreCajaDiario();
    }

    private void inicializarVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(contenedorPantallas, BorderLayout.CENTER);
    }

    private void inicializarPantallas() {
        panelMenuPrincipal = new PanelMenuPrincipal(this);
        panelCierreCaja = new PanelCierreCaja(this);

        contenedorPantallas.add(panelMenuPrincipal, MENU_PRINCIPAL);
        contenedorPantallas.add(new PanelAperturaCuenta(this), APERTURA_CUENTA);
        contenedorPantallas.add(new PanelConsumoPersonal(this), CONSUMO_PERSONAL);
        contenedorPantallas.add(panelCierreCaja, CIERRE_CAJA);
        contenedorPantallas.add(new PanelConsultaProductos(this), CONSULTA_PRODUCTOS);

        mostrarPantalla(MENU_PRINCIPAL);
    }

    /**
     * Simula el temporizador de la Tarea 2. Al iniciar avisa el último cierre
     * (por si a las 23:00 hs el sistema estaba cerrado) y después sigue
     * revisando para avisar el cierre del día cuando lleguen las 23:00 hs.
     */
    private void programarCierreCajaDiario() {
        notificarUltimoCierreCaja();
        Timer temporizador = new Timer(INTERVALO_REVISION_MS, e -> notificarUltimoCierreCaja());
        temporizador.start();
    }

    /**
     * Último cierre = hoy si ya son las 23:00 hs o más; si no, ayer.
     * Solo avisa cuando cambia la jornada, así no se repite el aviso.
     */
    private void notificarUltimoCierreCaja() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDate fechaUltimoCierre = ahora.toLocalTime().isBefore(HORA_DE_CIERRE)
            ? ahora.toLocalDate().minusDays(1)
            : ahora.toLocalDate();

        if (!fechaUltimoCierre.equals(fechaUltimoCierreNotificado)) {
            fechaUltimoCierreNotificado = fechaUltimoCierre;
            panelMenuPrincipal.presentarNotificacionCierreCaja(fechaUltimoCierre);
        }
    }

    @Override
    public void mostrarPantalla(String nombrePantalla) {
        cardLayout.show(contenedorPantallas, nombrePantalla);
    }

    @Override
    public void mostrarCierreDeCaja(LocalDate fechaCierre) {
        panelCierreCaja.presentarInformeCierreCaja(fechaCierre);
        mostrarPantalla(CIERRE_CAJA);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipalEncargado().setVisible(true));
    }
}
