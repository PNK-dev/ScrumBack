package pe.edu.pe.mspracticas.exception;

import lombok.Getter;

@Getter
public class ErrorResponse {
    private final int estado;
    private final String mensaje;

    public ErrorResponse(int estado, String mensaje) {
        this.estado = estado;
        this.mensaje = mensaje;
    }
}
