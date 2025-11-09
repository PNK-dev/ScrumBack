package pe.edu.upeu.msusuarios.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/.well-known")
public class OidcDiscoveryController {

    @Value("${security.oauth2.issuer}")
    private String issuer;
    @GetMapping(value = "/openid-configuration", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> openidConfiguration() {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put("issuer", issuer);
        cfg.put("jwks_uri", issuer + "/oauth2/jwks");
        cfg.put("authorization_endpoint", issuer + "/auth/login");
        cfg.put("token_endpoint", issuer + "/auth/login");
        cfg.put("response_types_supported", new String[]{"token"});
        cfg.put("subject_types_supported", new String[]{"public"});
        cfg.put("id_token_signing_alg_values_supported", new String[]{"RS256"});
        return cfg;
    }
}
