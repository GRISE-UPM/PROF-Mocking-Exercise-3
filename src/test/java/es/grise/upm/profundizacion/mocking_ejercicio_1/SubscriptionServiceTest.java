package es.grise.upm.profundizacion.mocking_ejercicio_1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private Client cliente;

    private SubscriptionService servicio;
    private Message mensaje;

    @BeforeEach
    void preparar() {
        servicio = new SubscriptionService();
        mensaje = new Aviso("Cambio de aula");
    }

    @Test
    @DisplayName("El alta registra al cliente y rechaza una segunda suscripción")
    void registraAlClienteYRechazaElAltaDuplicada() throws NullClientException, ExistingClientException {
        servicio.addSubscriber(cliente);

        assertThrows(ExistingClientException.class,
                () -> servicio.addSubscriber(cliente));
    }

    @Test
    @DisplayName("Tras la baja, el servicio no consulta si el cliente tiene correo")
    void noConsultaElCorreoDelClienteDadoDeBaja()
            throws NullClientException, ExistingClientException, NonExistingClientException {
        servicio.addSubscriber(cliente);
        servicio.removeSubscriber(cliente);

        servicio.sendMessage(mensaje);

        verify(cliente, never()).hasEmail();
    }

    @Test
    @DisplayName("El cliente suscrito con correo recibe el mismo mensaje una vez")
    void enviaElMismoMensajeUnaVezAlClienteConCorreo() throws NullClientException, ExistingClientException {
        when(cliente.hasEmail()).thenReturn(true);
        servicio.addSubscriber(cliente);

        servicio.sendMessage(mensaje);

        verify(cliente, times(1)).receiveMessage(same(mensaje));
    }

    private record Aviso(String texto) implements Message {
    }
}
