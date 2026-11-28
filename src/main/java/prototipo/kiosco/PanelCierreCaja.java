package prototipo.kiosco;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Tarea 2: "Un Encargado recibe un Informe de Cierre de Caja al final de la jornada, 23 hs (T)".
 * Muestra el informe de la jornada elegida en la notificación, con subtotales de ingresos y
 * egresos por medio de pago (incluso los que dieron $ 0), sus totales y el total neto.
 * Permite imprimirlo o guardarlo como PDF. Los importes son datos simulados.
 */
public class PanelCierreCaja extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat FORMATO_MONEDA =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-AR"));
    private static final String[] COLUMNAS = {"Medio de pago", "Subtotal"};
    private static final String[] MEDIOS_DE_PAGO = {"Efectivo", "Transferencia", "Tarjeta de débito"};

    private final JLabel lblFechaCierre = new JLabel();
    private final DefaultTableModel modeloIngresos = crearModeloTabla();
    private final DefaultTableModel modeloEgresos = crearModeloTabla();
    private final JLabel lblTotalIngresos = new JLabel();
    private final JLabel lblTotalEgresos = new JLabel();
    private final JLabel lblTotalNeto = new JLabel();

    private LocalDate fechaCierre;
    private BigDecimal[] subtotalesIngresos = new BigDecimal[0];
    private BigDecimal[] subtotalesEgresos = new BigDecimal[0];
    private BigDecimal totalIngresos = BigDecimal.ZERO;
    private BigDecimal totalEgresos = BigDecimal.ZERO;
    private BigDecimal totalNeto = BigDecimal.ZERO;

    public PanelCierreCaja(NavegadorPantallas navegador) {
        setLayout(new BorderLayout(0, 16));
        EstilosUI.aplicarMargenGeneral(this);

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Informe de Cierre de Caja");
        titulo.setFont(EstilosUI.fuenteTitulo());
        lblFechaCierre.setFont(EstilosUI.fuenteSubtitulo());
        encabezado.add(titulo);
        encabezado.add(lblFechaCierre);
        add(encabezado, BorderLayout.NORTH);

        JPanel contenedorDetalle = new JPanel(new BorderLayout());
        contenedorDetalle.setOpaque(false);

        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 16, 0));
        panelTablas.setOpaque(false);
        panelTablas.add(crearPanelDetalle("Ingresos del día según medio de pago", modeloIngresos, lblTotalIngresos));
        panelTablas.add(crearPanelDetalle("Egresos del día según medio de pago", modeloEgresos, lblTotalEgresos));

        lblTotalNeto.setFont(EstilosUI.fuenteTitulo());
        lblTotalNeto.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        contenedorDetalle.add(panelTablas, BorderLayout.CENTER);
        contenedorDetalle.add(lblTotalNeto, BorderLayout.SOUTH);
        add(contenedorDetalle, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        acciones.setOpaque(false);

        JButton btnVolver = new JButton("Volver al menú");
        btnVolver.addActionListener(e -> navegador.mostrarPantalla(VentanaPrincipalEncargado.MENU_PRINCIPAL));

        JButton btnImprimir = EstilosUI.crearBotonPrincipal("Imprimir");
        btnImprimir.addActionListener(e -> imprimirInformeCierreCaja());

        JButton btnDescargarPdf = EstilosUI.crearBotonPrincipal("Descargar PDF");
        btnDescargarPdf.addActionListener(e -> descargarInformeCierreCajaPdf());

        acciones.add(btnVolver);
        acciones.add(btnImprimir);
        acciones.add(btnDescargarPdf);
        add(acciones, BorderLayout.SOUTH);
    }

    /**
     * Carga y muestra el informe de la jornada indicada.
     * En el prototipo los importes se simulan a partir de la fecha.
     */
    public void presentarInformeCierreCaja(LocalDate fechaCierre) {
        this.fechaCierre = fechaCierre;
        simularDatosDeLaJornada(fechaCierre);

        lblFechaCierre.setText("Jornada del " + fechaCierre.format(FORMATO_FECHA));
        cargarTabla(modeloIngresos, subtotalesIngresos);
        cargarTabla(modeloEgresos, subtotalesEgresos);
        lblTotalIngresos.setText("Total de ingresos: " + FORMATO_MONEDA.format(totalIngresos));
        lblTotalEgresos.setText("Total de egresos: " + FORMATO_MONEDA.format(totalEgresos));
        lblTotalNeto.setText("Total (ingresos − egresos): " + FORMATO_MONEDA.format(totalNeto));
    }

    /**
     * Abre el diálogo de impresión del sistema operativo con el informe.
     */
    private void imprimirInformeCierreCaja() {
        try {
            armarDocumentoInforme().print(null, null, true, null, null, true);
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                "No se pudo imprimir el informe: " + ex.getMessage(),
                "Error de impresión", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Envía el informe a la impresora virtual "Microsoft Print to PDF" que trae Windows 10;
     * Windows pide dónde guardar el archivo.
     */
    private void descargarInformeCierreCajaPdf() {
        PrintService impresoraPdf = buscarImpresoraPdf();
        if (impresoraPdf == null) {
            JOptionPane.showMessageDialog(this,
                "No se encontró una impresora PDF (por ejemplo \"Microsoft Print to PDF\").\n"
                    + "Podés usar \"Imprimir\" y elegir otra impresora.",
                "Impresora PDF no disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            armarDocumentoInforme().print(null, null, false, impresoraPdf, null, true);
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this,
                "No se pudo generar el PDF: " + ex.getMessage(),
                "Error al generar PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    private PrintService buscarImpresoraPdf() {
        for (PrintService impresora : PrintServiceLookup.lookupPrintServices(null, null)) {
            if (impresora.getName().toLowerCase(Locale.ROOT).contains("pdf")) {
                return impresora;
            }
        }
        return null;
    }

    /**
     * Documento imprimible con el mismo contenido que se ve en pantalla.
     */
    private JEditorPane armarDocumentoInforme() {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:sans-serif; font-size:11pt'>");
        html.append("<h2>Informe de Cierre de Caja</h2>");
        html.append("<p>Kiosco San Antonio &mdash; Jornada del ")
            .append(fechaCierre == null ? "-" : fechaCierre.format(FORMATO_FECHA)).append("</p>");
        agregarTablaHtml(html, "Ingresos del día según medio de pago", subtotalesIngresos, totalIngresos,
            "Total de ingresos");
        agregarTablaHtml(html, "Egresos del día según medio de pago", subtotalesEgresos, totalEgresos,
            "Total de egresos");
        html.append("<h3>Total (ingresos &minus; egresos): ").append(FORMATO_MONEDA.format(totalNeto))
            .append("</h3>");
        html.append("</body></html>");
        return new JEditorPane("text/html", html.toString());
    }

    private void agregarTablaHtml(StringBuilder html, String titulo, BigDecimal[] subtotales,
                                  BigDecimal total, String etiquetaTotal) {
        html.append("<h3>").append(titulo).append("</h3>");
        html.append("<table border='1' cellspacing='0' cellpadding='4'>");
        html.append("<tr><th>Medio de pago</th><th>Subtotal</th></tr>");
        for (int i = 0; i < subtotales.length; i++) {
            html.append("<tr><td>").append(MEDIOS_DE_PAGO[i]).append("</td><td align='right'>")
                .append(FORMATO_MONEDA.format(subtotales[i])).append("</td></tr>");
        }
        html.append("<tr><td><b>").append(etiquetaTotal).append("</b></td><td align='right'><b>")
            .append(FORMATO_MONEDA.format(total)).append("</b></td></tr>");
        html.append("</table>");
    }

    /**
     * Datos de ejemplo: cambian según la fecha y siempre hay al menos un medio de pago en $ 0
     * (Tarjeta de débito en egresos), como pide el informe.
     */
    private void simularDatosDeLaJornada(LocalDate fecha) {
        Random aleatorio = new Random(fecha.toEpochDay());
        subtotalesIngresos = new BigDecimal[] {
            importeEntre(aleatorio, 250_000, 500_000),
            importeEntre(aleatorio, 120_000, 300_000),
            importeEntre(aleatorio, 40_000, 150_000)
        };
        subtotalesEgresos = new BigDecimal[] {
            importeEntre(aleatorio, 8_000, 40_000),
            aleatorio.nextBoolean() ? importeEntre(aleatorio, 5_000, 20_000) : BigDecimal.ZERO,
            BigDecimal.ZERO
        };
        totalIngresos = sumar(subtotalesIngresos);
        totalEgresos = sumar(subtotalesEgresos);
        totalNeto = totalIngresos.subtract(totalEgresos);
    }

    private static BigDecimal importeEntre(Random aleatorio, int minimo, int maximo) {
        int importe = minimo + aleatorio.nextInt(maximo - minimo);
        return BigDecimal.valueOf(importe - importe % 50L);
    }

    private static BigDecimal sumar(BigDecimal[] importes) {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal importe : importes) {
            total = total.add(importe);
        }
        return total;
    }

    private void cargarTabla(DefaultTableModel modelo, BigDecimal[] subtotales) {
        modelo.setRowCount(0);
        for (int i = 0; i < subtotales.length; i++) {
            modelo.addRow(new Object[] {MEDIOS_DE_PAGO[i], FORMATO_MONEDA.format(subtotales[i])});
        }
    }

    private static DefaultTableModel crearModeloTabla() {
        return new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel crearPanelDetalle(String titulo, DefaultTableModel modelo, JLabel lblTotal) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(EstilosUI.fuenteSubtitulo());
        panel.add(lblTitulo, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer alineadoDerecha = new DefaultTableCellRenderer();
        alineadoDerecha.setHorizontalAlignment(SwingConstants.RIGHT);
        tabla.getColumnModel().getColumn(1).setCellRenderer(alineadoDerecha);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblTotal.setFont(EstilosUI.fuenteSubtitulo());
        panel.add(lblTotal, BorderLayout.SOUTH);
        return panel;
    }
}
