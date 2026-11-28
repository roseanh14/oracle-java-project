
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Paths",
        description = "Shortest routes through the street network")
public class PathController {

    private final PathService service;

    public PathController(PathService service) {
        this.service = service;
    }

    // Prijme ID pocatecniho a ciloveho uzlu.
    // Service overi existenci obou uzlu.
    // Oracle NDM nacte sit CITY_NETWORK.
    // Dijkstruv algoritmus najde nejlevnejsi trasu.
    // Odpoved obsahuje uzly, hrany, nazvy a cenu.
    @Operation(
            summary = "Find shortest path",
            description = "Uses Oracle NDM Dijkstra with link COST values."
    )
    @GetMapping("/path")
    public PathResponse shortestPath(
            @Parameter(description = "Start node ID", example = "1")
            @RequestParam("from") long from,

            @Parameter(description = "Destination node ID", example = "20")
            @RequestParam("to") long to) {

        return service.findPath(from, to);
    }
}
