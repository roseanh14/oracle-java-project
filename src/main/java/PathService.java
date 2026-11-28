
import javax.sql.DataSource;
import java.sql.Connection;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import oracle.spatial.network.lod.LODNetworkManager;
import oracle.spatial.network.lod.NetworkAnalyst;
import oracle.spatial.network.lod.NetworkIO;
import oracle.spatial.network.lod.PointOnNet;
import oracle.spatial.network.lod.LogicalSubPath;
import oracle.spatial.network.lod.LogicalPath;

public class PathService {

    private final DataSource dataSource;
    private final JdbcTemplate jdbc;

    public PathService(DataSource dataSource, JdbcTemplate jdbc) {
        this.dataSource = dataSource;
        this.jdbc = jdbc;
    }

    public PathResponse findPath(long from, long to) {
        if (from <= 0 || to <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid node ID"
            );
        }

        String sql = """
            SELECT COUNT(*) FROM CITY_NETWORK_NODE$
            WHERE NODE_ID IN (?, ?)
            """;

        Integer count = jdbc.queryForObject(
                sql, Integer.class, from, to
        );

        int expected = from == to ? 1 : 2;

        if (count == null || count != expected) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Node does not exist"
            );
        }

        if (from == to) {
            return makeResponse(
                    new long[]{from}, new long[0], 0, from, to
            );
        }

        try (Connection connection = dataSource.getConnection()) {
            // Nacteni site z Oracle NDM
            NetworkIO reader = LODNetworkManager.getCachedNetworkIO(
                    connection, "CITY_NETWORK", "CITY_NETWORK", null
            );

            NetworkAnalyst analyst =
                    LODNetworkManager.getNetworkAnalyst(reader);

            // Nejkratsi cesta pomoci Oracle Dijkstra
            LogicalSubPath path = analyst.shortestPathDijkstra(
                    new PointOnNet(from), new PointOnNet(to), null
            );

            if (path == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Path does not exist"
                );
            }

            LogicalPath result = path.getReferencePath();

            return makeResponse(
                    result.getNodeIds(),
                    result.getLinkIds(),
                    path.getCost(),
                    from,
                    to
            );

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error finding path", e
            );
        }
    }

    // Nacteni nazvu uzlu ve stejnem poradi jako cesta
    private PathResponse makeResponse(
            long[] nodes, long[] links,
            double cost, long from, long to) {

        String[] names = new String[nodes.length];

        for (int i = 0; i < nodes.length; i++) {
            names[i] = jdbc.queryForObject(
                    "SELECT NODE_NAME FROM CITY_NETWORK_NODE$ WHERE NODE_ID = ?",
                    String.class, nodes[i]
            );
        }

        return new PathResponse(
                nodes, links, cost, from, to, names
        );
    }
}
