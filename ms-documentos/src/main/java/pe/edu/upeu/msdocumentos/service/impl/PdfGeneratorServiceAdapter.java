package pe.edu.upeu.msdocumentos.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;

import jakarta.servlet.ServletContext;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PdfGeneratorServiceAdapter {

    @Autowired
    private TemplateEngine templateEngine;

    @Autowired(required = false)
    private ServletContext servletContext;

    public ByteArrayOutputStream generar(String nombrePlantilla, Map<String, Object> variables) throws IOException {
        log.info("Generando PDF desde plantilla: {}", nombrePlantilla);

        Context context = new Context();
        if (variables != null) {
            context.setVariables(variables);
        }

        // Inyectar data URIs de imágenes comunes si no vienen en variables
        try {
            if (!context.getVariableNames().contains("logoDataUri")) {
                context.setVariable("logoDataUri", loadDataUri("static/img/upeu-logo.png", "image/png"));
            }
            if (!context.getVariableNames().contains("selloDataUri")) {
                context.setVariable("selloDataUri", loadDataUri("static/img/sello-institucional.png", "image/png"));
            }
        } catch (Exception e) {
            log.warn("No se pudieron cargar imágenes embebidas como data URI: {}", e.getMessage());
        }

        String htmlProcesado = templateEngine.process(nombrePlantilla, context);

        ConverterProperties props = new ConverterProperties();
        String baseUri = resolveBaseUri();
        if (baseUri != null) {
            props.setBaseUri(baseUri);
            log.info("iText baseUri: {}", baseUri);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        HtmlConverter.convertToPdf(htmlProcesado, baos, props);
        return baos;
    }

    private String resolveBaseUri() {
        try {
            // 1) Intentar con recursos del servlet (válido en despliegues WAR/exploded)
            if (servletContext != null) {
                try {
                    // Preferir "/static/" si existe
                    var staticUrl = servletContext.getResource("/static/");
                    if (staticUrl != null) {
                        return ensureTrailingSlash(staticUrl.toExternalForm());
                    }
                } catch (Exception ignored) {
                }
            }

            // 2) Fallback robusto: URL de classpath (funciona dentro de JAR)
            ClassPathResource staticRes = new ClassPathResource("static/");
            if (staticRes.exists()) {
                return ensureTrailingSlash(staticRes.getURL().toExternalForm());
            }

            // 3) Sin fallback al root del servlet (evitar Tomcat temp). Como último recurso, null.
        } catch (Exception e) {
            log.warn("No se pudo resolver baseUri para recursos estáticos", e);
        }
        return null;
    }

    private String ensureTrailingSlash(String uri) {
        if (uri == null || uri.isEmpty()) return uri;
        return uri.endsWith("/") ? uri : uri + "/";
    }

    private String loadDataUri(String classpathLocation, String mimeType) throws IOException {
        ClassPathResource res = new ClassPathResource(classpathLocation);
        try (InputStream is = res.getInputStream()) {
            byte[] bytes = is.readAllBytes();
            String b64 = Base64.getEncoder().encodeToString(bytes);
            return "data:" + mimeType + ";base64," + b64;
        }
    }
}

