package pe.edu.pe.mspracticas.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class EstadoConverter implements AttributeConverter<Estado, Integer> {
    @Override
    public Integer convertToDatabaseColumn(Estado attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public Estado convertToEntityAttribute(Integer dbData) {
        return Estado.fromCode(dbData);
    }
}
