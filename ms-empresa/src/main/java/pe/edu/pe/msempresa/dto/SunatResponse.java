package pe.edu.pe.msempresa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class SunatResponse {
    private String ruc;
    
    @JsonProperty("razonSocial")
    private String razonSocial;
    
    @JsonProperty("tipoDocumento")
    private String tipoDocumento;
    
    @JsonProperty("nombreComercial")
    private String nombreComercial;
    
    @JsonProperty("fechaInscripcion")
    private String fechaInscripcion;
    
    @JsonProperty("fechaInicioActividades")
    private String fechaInicioActividades;
    
    private String estado;
    private String condicion;
    private String direccion;
    private String departamento;
    private String provincia;
    private String distrito;
    
    @JsonProperty("actividadEconomica")
    private String actividadEconomica;
    
    @JsonProperty("sistemaEmision")
    private String sistemaEmision;
    
    @JsonProperty("sistemaContabilidad")
    private String sistemaContabilidad;
    
    @JsonProperty("comercioExterior")
    private String comercioExterior;
    
    @JsonProperty("sistemaFacturacion")
    private String sistemaFacturacion;
    
    private String ubigeo;
}