package pe.edu.upeu.msdocumentos.service.mapper;

import java.util.HashMap;
import java.util.Map;

import pe.edu.upeu.msdocumentos.domain.CartaPresentacion;

public final class CartaPresentacionMapper {

    private CartaPresentacionMapper() {}

    public static Map<String, Object> toTemplateVariables(CartaPresentacion c) {
        Map<String, Object> vars = new HashMap<>();
        if (c == null) return vars;

        vars.put("uniNombre", c.getUniNombre());
        vars.put("facultad", c.getFacultad());
        vars.put("programa", c.getPrograma());
        vars.put("eslogan", c.getEslogan());

        vars.put("numeroCarta", c.getNumeroCarta());
        vars.put("lugarFecha", c.getLugarFecha());

        vars.put("destinatarioNombre", c.getDestinatarioNombre());
        vars.put("destinatarioCargo", c.getDestinatarioCargo());
        vars.put("destinatarioEmpresa", c.getDestinatarioEmpresa());

        vars.put("alumnoNombre", c.getAlumnoNombre());
        vars.put("alumnoCodigo", c.getAlumnoCodigo());
        vars.put("alumnoCiclo", c.getAlumnoCiclo());
        vars.put("escuelaProfesional", c.getEscuelaProfesional());
        vars.put("universidad", c.getUniversidad());
        vars.put("areaPracticas", c.getAreaPracticas());

        vars.put("firmanteNombre", c.getFirmanteNombre());
        vars.put("firmanteCargo", c.getFirmanteCargo());
        vars.put("firmanteUnidad", c.getFirmanteUnidad());
        vars.put("firmaImagen", c.getFirmaImagen());
        vars.put("piePagina", c.getPiePagina());

        return vars;
    }
}

