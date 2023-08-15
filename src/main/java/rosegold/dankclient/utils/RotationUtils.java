package rosegold.dankclient.utils;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.object.Rotation;

public class RotationUtils {
    public static Rotation startRot;
    public static Rotation endRot;
    private static long startTime;
    private static long endTime;

    public static boolean done = true;
    public static void smoothLook(Rotation rotation, long time) {
        smoothLook(rotation, time, false, false);
    }
    public static void smoothLook(Rotation rotation, long time, boolean yawOnly, boolean pitchOnly) {
        if (yawOnly && pitchOnly) return;
        done = false;
        startRot = new Rotation(DankClient.mc.player.rotationPitch, DankClient.mc.player.rotationYaw);

        Rotation neededChange = getNeededChange(startRot, rotation);

        if (yawOnly) {
            endRot = new Rotation(startRot.pitch, startRot.yaw + neededChange.yaw);
        } else if (pitchOnly) {
            endRot = new Rotation(startRot.pitch + neededChange.pitch, startRot.yaw);
        } else {
            endRot = new Rotation(startRot.pitch + neededChange.pitch, startRot.yaw + neededChange.yaw);
        }

        startTime = System.currentTimeMillis();
        endTime = System.currentTimeMillis() + time;
    }

    public static Rotation getRotation(final Vec3d from, final Vec3d to) {
        double diffX = to.x - from.x;
        double diffY = to.y - from.y;
        double diffZ = to.z - from.z;
        double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float pitch = (float) -Math.atan2(dist, diffY);
        float yaw = (float) Math.atan2(diffZ, diffX);
        pitch = (float) wrapAngleTo180((pitch * 180F / Math.PI + 90) * -1);
        yaw = (float) wrapAngleTo180((yaw * 180 / Math.PI) - 90);

        return new Rotation(pitch, yaw);
    }

    public static Rotation getRotation(Vec3d vec3) {
        return getRotation(new Vec3d(DankClient.mc.player.posX, DankClient.mc.player.posY + DankClient.mc.player.getEyeHeight(), DankClient.mc.player.posZ), vec3);
    }

    public static Rotation getRotation(BlockPos block) {
        return getRotation(new Vec3d(block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5));
    }

    public static Rotation getNeededChange(Rotation startRot, Rotation endRot) {
        float yawDiff = wrapAngleTo180(endRot.yaw) - wrapAngleTo180(startRot.yaw);

        if (yawDiff <= -180) {
            yawDiff += 360;
        } else if (yawDiff > 180) {
            yawDiff -= 360;
        }

        return new Rotation(endRot.pitch - startRot.pitch, yawDiff);
    }

    public static float wrapAngleTo180(float angle) {
        return (float) (angle - Math.floor(angle / 360 + 0.5) * 360);
    }

    public static double wrapAngleTo180(double angle) {
        return angle - Math.floor(angle / 360 + 0.5) * 360;
    }

    private static float interpolate(float start, float end) {
        return (end - start) * easeOutCubic((float) (System.currentTimeMillis() - startTime) / (endTime - startTime)) + start;
    }

    public static float easeOutCubic(double number) {
        return (float) Math.max(0, Math.min(1, 1 - Math.pow(1 - number, 3)));
    }

    public static void reset() {
        done = true;
        startRot = null;
        endRot = null;
        startTime = 0;
        endTime = 0;
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (System.currentTimeMillis() <= endTime) {
            DankClient.mc.player.rotationPitch = interpolate(startRot.pitch, endRot.pitch);
            DankClient.mc.player.rotationYaw = interpolate(startRot.yaw, endRot.yaw);
        } else {
            if (!done) {
                DankClient.mc.player.rotationYaw = endRot.yaw;
                DankClient.mc.player.rotationPitch = endRot.pitch;

                reset();
            }
        }
    }
}
