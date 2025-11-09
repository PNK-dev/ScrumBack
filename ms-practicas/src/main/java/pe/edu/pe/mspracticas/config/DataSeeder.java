package pe.edu.pe.mspracticas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.edu.pe.mspracticas.domain.Pasos;
import pe.edu.pe.mspracticas.enums.Estado;
import pe.edu.pe.mspracticas.repository.PasosRepository;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedPasos(PasosRepository pasosRepository) {
        return args -> {
            if (pasosRepository.count() > 0) return; // ya hay datos, no sembrar

            // 1. Elegir empresa (sin documento)
            Pasos p1 = new Pasos();
            p1.setNombre("Elegir empresa");
            p1.setNombrecorto("ELEGIR_EMPRESA");
            p1.setEstado(Estado.ACTIVO);
            p1.setDocumentos(false);

            // 2. Validación de empresa (sin documento)
            Pasos p2 = new Pasos();
            p2.setNombre("Validación de empresa");
            p2.setNombrecorto("VALIDACION_EMPRESA");
            p2.setEstado(Estado.ACTIVO);
            p2.setDocumentos(false);

            // 3. Carta de presentación (documento, lo sube secretaria)
            Pasos p3 = new Pasos();
            p3.setNombre("Carta de presentación");
            p3.setNombrecorto("CARTA_PRESENTACION");
            p3.setEstado(Estado.ACTIVO);
            p3.setDocumentos(true);

            // 4. Carta de aceptación (documento, lo sube estudiante)
            Pasos p4 = new Pasos();
            p4.setNombre("Suba su carta de aceptación");
            p4.setNombrecorto("CARTA_ACEPTACION");
            p4.setEstado(Estado.ACTIVO);
            p4.setDocumentos(true);

            // 5. Convenio (documento, coordinador)
            Pasos p5 = new Pasos();
            p5.setNombre("Convenio");
            p5.setNombrecorto("CONVENIO");
            p5.setEstado(Estado.ACTIVO);
            p5.setDocumentos(true);

            // 6. Plan de trabajo (documento, estudiante o coordinador)
            Pasos p6 = new Pasos();
            p6.setNombre("Plan de trabajo");
            p6.setNombrecorto("PLAN_TRABAJO");
            p6.setEstado(Estado.ACTIVO);
            p6.setDocumentos(true);

            // 7. Tutor (sin documento)
            Pasos p7 = new Pasos();
            p7.setNombre("Tutor");
            p7.setNombrecorto("TUTOR");
            p7.setEstado(Estado.ACTIVO);
            p7.setDocumentos(false);

            // 8. Subir evaluación (documento, estudiante)
            Pasos p8 = new Pasos();
            p8.setNombre("Subir evaluación");
            p8.setNombrecorto("EVALUACION");
            p8.setEstado(Estado.ACTIVO);
            p8.setDocumentos(true);

            Pasos p9 = new Pasos();
            p9.setNombre("Solicite la constancia a su empresa");
            p9.setNombrecorto("CONSTANCIA_EMPRESA");
            p9.setEstado(Estado.ACTIVO);
            p9.setDocumentos(true);

            Pasos p10 = new Pasos();
            p10.setNombre("No olvide subir su informe");
            p10.setNombrecorto("INFORME_FINAL");
            p10.setEstado(Estado.ACTIVO);
            p10.setDocumentos(true);

            pasosRepository.save(p1);
            pasosRepository.save(p2);
            pasosRepository.save(p3);
            pasosRepository.save(p4);
            pasosRepository.save(p5);
            pasosRepository.save(p6);
            pasosRepository.save(p7);
            pasosRepository.save(p8);
            pasosRepository.save(p9);
            pasosRepository.save(p10);
        };
    }
}
