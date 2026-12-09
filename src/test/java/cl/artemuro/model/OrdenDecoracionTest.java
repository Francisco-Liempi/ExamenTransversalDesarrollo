package cl.artemuro.model;

import cl.artemuro.model.exception.ValidacionNegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrdenDecoracionTest {

    private Cliente crearClienteValido() {
        return new Cliente("ENT-0001", "Cafetería Bruma Austral", "contacto@bruma.cl");
    }

    @Test
    void calcularValorPinturaRugosa() throws ValidacionNegocioException {
        Pintura pintura = new Pintura(
                "MUR-0001",
                "Mural fachada",
                2,
                EstadoOrden.PENDIENTE,
                crearClienteValido(),
                10,
                SuperficiePintura.RUGOSA);

        pintura.validar();
        assertEquals(3000, pintura.calcularValor());
        assertEquals("$3.000", pintura.getValorFormateado());
    }

    @Test
    void calcularValorViniloPvcBrillante() throws ValidacionNegocioException {
        Vinilo vinilo = new Vinilo(
                "MUR-0002",
                "Señalética pasillo",
                3,
                EstadoOrden.PENDIENTE,
                crearClienteValido(),
                MaterialVinilo.PVC,
                AcabadoVinilo.BRILLANTE);

        vinilo.validar();
        assertEquals(12000, vinilo.calcularValor());
        assertEquals("$12.000", vinilo.getValorFormateado());
    }

    @Test
    void calcularValorPinturaLisaYViniloPapelMate() throws ValidacionNegocioException {
        Pintura pinturaLisa = new Pintura(
                "MUR-0010", "Mural interior", 3, EstadoOrden.EN_PROCESO,
                crearClienteValido(), 20, SuperficiePintura.LISA);
        Vinilo viniloMate = new Vinilo(
                "MUR-0011", "Gráfica caja", 2, EstadoOrden.FINALIZADA,
                crearClienteValido(), MaterialVinilo.PAPEL, AcabadoVinilo.MATE);

        assertEquals(3000, pinturaLisa.calcularValor());
        assertEquals(4000, viniloMate.calcularValor());
        assertTrue(pinturaLisa.obtenerResumen().contains("superficie lisa"));
        assertTrue(viniloMate.obtenerResumen().contains("material papel"));
    }

    @Test
    void validarRechazaDatosInvalidos() {
        Cliente clienteValido = crearClienteValido();

        Pintura codigoInvalido = new Pintura("ABC-0001", "Desc", 2, EstadoOrden.PENDIENTE,
                clienteValido, 10, SuperficiePintura.LISA);
        assertThrows(ValidacionNegocioException.class, codigoInvalido::validar);

        Pintura descripcionVacia = new Pintura("MUR-0003", "   ", 2, EstadoOrden.PENDIENTE,
                clienteValido, 10, SuperficiePintura.LISA);
        assertThrows(ValidacionNegocioException.class, descripcionVacia::validar);

        Pintura sectoresFueraDeRango = new Pintura("MUR-0004", "Desc", 101, EstadoOrden.PENDIENTE,
                clienteValido, 10, SuperficiePintura.LISA);
        assertThrows(ValidacionNegocioException.class, sectoresFueraDeRango::validar);

        Pintura metrosFueraDeRango = new Pintura("MUR-0005", "Desc", 2, EstadoOrden.PENDIENTE,
                clienteValido, 501, SuperficiePintura.LISA);
        assertThrows(ValidacionNegocioException.class, metrosFueraDeRango::validar);

        Cliente correoInvalido = new Cliente("ENT-0002", "Cliente", "correo-invalido");
        assertThrows(ValidacionNegocioException.class, correoInvalido::validar);

        Cliente codigoClienteInvalido = new Cliente("CLI-0002", "Cliente", "a@b.cl");
        assertThrows(ValidacionNegocioException.class, codigoClienteInvalido::validar);
    }
}
