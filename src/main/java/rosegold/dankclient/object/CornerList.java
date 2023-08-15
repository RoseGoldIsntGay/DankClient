package rosegold.dankclient.object;

import com.google.gson.annotations.Expose;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

public class CornerList {
    @Expose
    public boolean enabled;
    @Expose
    public String name;
    @Expose
    public HashMap<Integer, Corner> corners;

    public CornerList(String name) {
        this.enabled = false;
        this.corners = new HashMap<>();
        this.name = name;
    }

    public Corner getValue(Corner cornerIn) {
        for (Corner corner : this.corners.values()) {
            if (corner.equals(cornerIn)) {
                return corner;
            }
        }

        return null;
    }

    public void removeValue(Corner waypointIn) {
        int key = -1;
        for (Map.Entry<Integer, Corner> entry : this.corners.entrySet()) {
            if (entry.getValue().equals(waypointIn)) {
                key = entry.getKey();
            }
        }

        if (key != -1) {
            this.corners.remove(key);
        }
    }

    public boolean containsValue(BlockPos blockPos) {
        for (Corner waypoint : this.corners.values()) {
            if (waypoint.equals(blockPos)) {
                return true;
            }
        }

        return false;
    }

    public Integer getKey(BlockPos blockPos) {
        for (Map.Entry<Integer, Corner> entry : this.corners.entrySet()) {
            if (entry.getValue().equals(blockPos)) {
                return entry.getKey();
            }
        }

        return null;
    }

    public Integer getEmptyIndex() {
        if (this.corners.isEmpty()) return 0;

        for (int i = 0; i < getLastIndex(); i++) {
            if (!this.corners.containsKey(i)) return i;
        }

        return getLastIndex() + 1;
    }


    public Integer getFirstIndex() {
        int firstIndex = 0;

        for (int index : this.corners.keySet()) {
            if (index < firstIndex) firstIndex = index;
        }

        return firstIndex;
    }

    public Integer getLastIndex() {
        int lastIndex = 0;

        for (int index : this.corners.keySet()) {
            if (index > lastIndex) lastIndex = index;
        }

        return lastIndex;
    }

    public Integer getNextIndex(int index) {
        int nextIndex = -1;
        for (Integer key : this.corners.keySet()) {
            if (key > index) {
                nextIndex = key;
                break;
            }
        }

        if (nextIndex == -1) {
            nextIndex = getFirstIndex();
        }

        return nextIndex;
    }
}
