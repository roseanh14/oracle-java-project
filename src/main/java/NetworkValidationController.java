
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/network")
@Tag(name = "Network Validation",
        description = "Oracle Spatial network validation")
public class NetworkValidationController {

    private final JdbcTemplate jdbc;

    public NetworkValidationController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Operation(
            summary = "Validate CITY_NETWORK",
            description = "Checks the network using Oracle SDO_NET.VALIDATE_NETWORK"
    )
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate() {

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("network", "CITY_NETWORK");

        try {
            // Oracle zkontroluje validitu site
            String validation = jdbc.queryForObject(
                    "SELECT SDO_NET.VALIDATE_NETWORK('CITY_NETWORK', 'TRUE') FROM DUAL",
                    String.class
            );

            // Pocet uzlu a hran v databazi
            Integer nodes = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM CITY_NETWORK_NODE$",
                    Integer.class
            );

            Integer links = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM CITY_NETWORK_LINK$",
                    Integer.class
            );

            boolean valid = "TRUE".equalsIgnoreCase(validation);

            result.put("valid", valid);
            result.put("oracleResult", validation);
            result.put("nodeCount", nodes);
            result.put("linkCount", links);

            if (valid) {
                result.put("message", "Network is valid");
            } else {
                result.put("message", "Network is not valid");
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("valid", null);
            result.put("message", "Network validation could not be completed");
            result.put("errorType", e.getClass().getSimpleName());

            return ResponseEntity.status(
                    HttpStatus.SERVICE_UNAVAILABLE
            ).body(result);
        }
    }
}
