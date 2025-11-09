package pe.edu.pe.mspracticas.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class EstadoPracticasConverter implements AttributeConverter<EstadoPracticas, Integer> {
    @Override
    public Integer convertToDatabaseColumn(EstadoPracticas attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case ACTIVO -> 1;
            case INACTIVO -> 0;
            case SUSPENDIDO -> 2;
            case OBSERVADO -> 3;
            case FINALIZADO -> 4;
            case PORVALIDAR -> 5;
        };
    }

    @Override
    public EstadoPracticas convertToEntityAttribute(Integer dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case 1 -> EstadoPracticas.ACTIVO;
            case 0 -> EstadoPracticas.INACTIVO;
            case 2 -> EstadoPracticas.SUSPENDIDO;
            case 3 -> EstadoPracticas.OBSERVADO;
            case 4 -> EstadoPracticas.FINALIZADO;
            case 5 -> EstadoPracticas.PORVALIDAR;
            default -> null;
        };
    }
}
