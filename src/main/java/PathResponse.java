
public record PathResponse(
        long[] nodes,
        long[] links,
        double totalWeight,
        long fromNodeId,
        long toNodeId,
        String[] nodeNames
) {
}
