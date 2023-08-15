package rosegold.dankclient.object;

import com.google.gson.annotations.Expose;
import net.minecraft.util.math.BlockPos;

public class Corner {
    @Expose
    public String name;
    @Expose
    public int x;
    @Expose
    public int y;
    @Expose
    public int z;

    public Corner(String name, int x, int y, int z) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Corner(String name, BlockPos pos) {
        this.name = name;
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }

    public BlockPos getBlockPos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Corner)) {
            return false;
        }

        Corner blockPosition = (Corner) object;

        return this.x == blockPosition.x && this.y == blockPosition.y && this.z == blockPosition.z;
    }
}
