package sayTheSpire.map;

import java.util.HashMap;
import java.util.HashSet;

/**
 * Counts the rooms of one type on every route forward from a node, up to the boss. The node itself counts as the
 * first room of each route. Paths that need flight (Winged Boots) are not followed.
 */
public class PathSummary {

    private final String roomName;
    private final HashMap<String, int[]> memo;
    private final HashSet<String> reachable;
    private final int most, fewest;

    public PathSummary(VirtualMapNode start, String roomName) {
        this.roomName = roomName;
        this.memo = new HashMap();
        this.reachable = new HashSet();
        int[] result = this.visit(start);
        this.most = result[0];
        this.fewest = result[1];
    }

    private static String key(VirtualMapNode node) {
        return node.getX() + "," + node.getY();
    }

    /** Returns {most, fewest} rooms of the type on a single route starting at node. */
    private int[] visit(VirtualMapNode node) {
        String key = key(node);
        if (this.memo.containsKey(key))
            return this.memo.get(key);
        int self = 0;
        if (node.getRoomTypeKey().equals(this.roomName)) {
            self = 1;
            this.reachable.add(key);
        }
        int most = 0, fewest = 0;
        boolean hasNext = false;
        for (VirtualMapEdge edge : node.getEdges()) {
            if (edge.getRequiresFlight() || !edge.getIsForward())
                continue;
            int[] next = this.visit(edge.getEnd());
            if (!hasNext) {
                most = next[0];
                fewest = next[1];
                hasNext = true;
            } else {
                most = Math.max(most, next[0]);
                fewest = Math.min(fewest, next[1]);
            }
        }
        int[] result = { most + self, fewest + self };
        this.memo.put(key, result);
        return result;
    }

    public int getMost() {
        return this.most;
    }

    public int getFewest() {
        return this.fewest;
    }

    public int getReachable() {
        return this.reachable.size();
    }
}
