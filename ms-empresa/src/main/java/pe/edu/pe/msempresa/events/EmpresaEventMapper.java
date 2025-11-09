package pe.edu.pe.msempresa.events;

import org.springframework.stereotype.Component;
import pe.edu.pe.msempresa.domain.Empresa;
import pe.edu.pe.msempresa.events.EmpresaEvent;

@Component
public class EmpresaEventMapper {
    public EmpresaEvent toEvent(Empresa e) {
        EmpresaEvent ev = new EmpresaEvent();
        ev.setIdEmpresa(e.getIdEmpresa());
        ev.setRuc(e.getRuc());
        ev.setRazonSocial(e.getRazonSocial());
        ev.setCorreo(e.getCorreo());
        ev.setEstado(e.getEstado());
        ev.setTelefono(e.getTelefono());
        ev.setDireccion(e.getDireccion());
        ev.setAnio(e.getAnio());
        ev.setLogoUrl(e.getLogoUrl());
        return ev;
    }
}
