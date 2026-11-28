package prototipo.kiosco;

import java.time.LocalDate;

/**
 * Contrato mínimo para cambiar entre pantallas del prototipo.
 */
public interface NavegadorPantallas {
    void mostrarPantalla(String nombrePantalla);

    /**
     * Abre la pantalla del informe de cierre de caja con la jornada indicada
     * (Tarea 2: el Encargado llega acá al seleccionar la notificación).
     */
    void mostrarCierreDeCaja(LocalDate fechaCierre);
}
