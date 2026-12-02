package sayTheSpire.ui.navigators;

import sayTheSpire.InfoControls;
import sayTheSpire.Output;
import sayTheSpire.localization.LocalizationContext;
import sayTheSpire.map.PathSummary;
import sayTheSpire.map.VirtualMap;
import sayTheSpire.map.VirtualMapNode;

/**
 * This class is responsible for all handling of viewing the map. Different MapNavigators are used for different
 * methods, such as tree or grid navigation.
 */
public abstract class MapNavigator {

    // Room types the path summary cycles through, most useful for route planning first
    private static final String[] summaryRoomNames = { "elite monster", "rest", "merchant", "treasure", "unknown",
            "monster" };

    private VirtualMap map;
    private VirtualMapNode viewingNode, lastSummaryNode;
    private int summaryRoomIndex;

    public MapNavigator(VirtualMap map) {
        this.map = map;
        this.viewingNode = null;
        this.lastSummaryNode = null;
        this.summaryRoomIndex = 0;
    }

    public VirtualMap getMap() {
        return this.map;
    }

    public VirtualMapNode getViewingNode() {
        return viewingNode;
    }

    public void setViewingNode(VirtualMapNode node) {
        this.viewingNode = node;
    }

    public void handleFocus(VirtualMapNode node, Boolean isFocus, Boolean shouldAnnounce) {
        if (node == null)
            return;
        this.setViewingNode(node);
        if (shouldAnnounce) {
            Output.text(node.getShort(), false);
        }
    }

    /** The node the path summary counts forward from. */
    public VirtualMapNode getSummaryNode() {
        return this.getViewingNode();
    }

    /**
     * Reads how many rooms of one type lie on the routes forward from the summary node. The room type sticks between
     * nodes so routes can be compared; asking again for the same node moves on to the next room type.
     */
    public void readPathSummary() {
        LocalizationContext localization = Output.localization.getContext("map");
        VirtualMapNode node = this.getSummaryNode();
        if (node == null) {
            Output.text(localization.localize("navigators.tree.no path"), false);
            return;
        }
        if (node.equals(this.lastSummaryNode))
            this.summaryRoomIndex = (this.summaryRoomIndex + 1) % summaryRoomNames.length;
        this.lastSummaryNode = node;
        String roomName = summaryRoomNames[this.summaryRoomIndex];
        PathSummary summary = new PathSummary(node, roomName);
        localization.put("room", localization.localize("names." + roomName));
        localization.put("most", summary.getMost());
        localization.put("fewest", summary.getFewest());
        localization.put("reachable", summary.getReachable());
        Output.text(localization.localize("summary.text"), false);
    }

    public abstract void control(InfoControls.Direction direction);

}
