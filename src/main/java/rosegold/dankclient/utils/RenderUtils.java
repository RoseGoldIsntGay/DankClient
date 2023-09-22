package rosegold.dankclient.utils;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;
import rosegold.dankclient.mixin.accessors.IRenderManager;
import rosegold.dankclient.object.Shader;

import java.awt.*;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static rosegold.dankclient.DankClient.mc;

public class RenderUtils {
    private static final VertexBuffer vertexBuffer = new VertexBuffer(DefaultVertexFormats.POSITION);
    private static final int vertexCount;
    private static final Shader shader = new Shader();

    static {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 1.0).endVertex();
        bufferBuilder.pos(0.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(0.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 0.0).endVertex();
        bufferBuilder.pos(1.0, 1.0, 1.0).endVertex();
        bufferBuilder.pos(1.0, 0.0, 1.0).endVertex();

        bufferBuilder.finishDrawing();
        vertexBuffer.bufferData(bufferBuilder.getByteBuffer());
        vertexCount = bufferBuilder.getVertexCount();
        bufferBuilder.reset();
    }

    public static void renderTracer(Entity entity, Color color, float partialTicks) {
        renderTracer(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, color, partialTicks);
    }

    public static void renderTracer(BlockPos blockPos, Color color, float partialTicks) {
        renderTracer(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, color, partialTicks);
    }

    public static void renderTracer(double posX, double posY, double posZ, Color color, float partialTicks) {
        Entity viewerEntity = mc.getRenderViewEntity();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        if (viewerEntity != null) {
            final double realX = viewerEntity.lastTickPosX + (viewerEntity.posX - viewerEntity.lastTickPosX) * partialTicks;
            final double realY = viewerEntity.lastTickPosY + (viewerEntity.posY - viewerEntity.lastTickPosY) * partialTicks;
            final double realZ = viewerEntity.lastTickPosZ + (viewerEntity.posZ - viewerEntity.lastTickPosZ) * partialTicks;

            Vec3d eyeVector = new Vec3d(0.0, 0.0, 1.0).rotatePitch((float) -Math.toRadians(mc.player.rotationPitch)).rotateYaw((float) -Math.toRadians(mc.player.rotationYaw)).addVector(realX, realY, realZ);

            GlStateManager.pushMatrix();
            GlStateManager.translate(-realX, -realY, -realZ);
            GlStateManager.disableTexture2D();
            GlStateManager.disableLighting();
            GL11.glDisable(3553);
            GlStateManager.enableBlend();
            GlStateManager.disableAlpha();
            GL11.glLineWidth(2f);
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            bufferBuilder.begin(3, DefaultVertexFormats.POSITION_COLOR);

            bufferBuilder.pos(eyeVector.x, eyeVector.y + viewerEntity.getEyeHeight(), eyeVector.z).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
            bufferBuilder.pos(posX, posY, posZ).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();

            Tessellator.getInstance().draw();

            GlStateManager.translate(realX, realY, realZ);
            GlStateManager.disableBlend();
            GlStateManager.enableAlpha();
            GlStateManager.enableTexture2D();
            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.popMatrix();
        }
    }

    public static void renderEntityESP(Entity entity, int color, float partialTicks) {
        renderEntityESP(entity, color, 0.5f, partialTicks);
    }

    public static void renderEntityESP(Entity entity, int color, float opacity, float partialTicks) {
        IRenderManager rm = (IRenderManager) mc.getRenderManager();

        double renderPosX = rm.getRenderPosX();
        double renderPosY = rm.getRenderPosY();
        double renderPosZ = rm.getRenderPosZ();

        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - renderPosX;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - renderPosY;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - renderPosZ;

        AxisAlignedBB bbox = entity.getEntityBoundingBox();
        if (bbox.maxX - bbox.minX == 0 && bbox.maxY - bbox.minY == 0 && bbox.maxZ - bbox.minZ == 0) {
            bbox = new AxisAlignedBB(entity.posX - 0.3, entity.posY, entity.posZ - 0.3, entity.posX + 0.3, entity.posY + 1.62, entity.posZ + 0.3);
        }
        AxisAlignedBB aabb = new AxisAlignedBB(
                bbox.minX - entity.posX + x,
                bbox.minY - entity.posY + y,
                bbox.minZ - entity.posZ + z,
                bbox.maxX - entity.posX + x,
                bbox.maxY - entity.posY + y,
                bbox.maxZ - entity.posZ + z
        );

        renderFilledBoundingBox(aabb, color, opacity);
    }

    public static void renderFilledBoundingBox(AxisAlignedBB aabb, int color, float opacity) {
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        float a = (color >> 24 & 0xFF) / 255.0F;
        float r = (color >> 16 & 0xFF) / 255.0F;
        float g = (color >> 8 & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        GlStateManager.color(r, g, b, a * opacity);
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.maxZ).endVertex();
        tessellator.draw();
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.minZ).endVertex();
        tessellator.draw();
        GlStateManager.color(r, g, b, a * opacity);
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.minZ).endVertex();
        tessellator.draw();
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.maxZ).endVertex();
        tessellator.draw();
        GlStateManager.color(r, g, b, a * opacity);
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.minZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.minZ).endVertex();
        tessellator.draw();
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(aabb.minX, aabb.minY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.minY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.maxX, aabb.maxY, aabb.maxZ).endVertex();
        bufferBuilder.pos(aabb.minX, aabb.maxY, aabb.maxZ).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void renderWaypointText(String str, BlockPos blockPos, float partialTicks) {
        renderWaypointText(str, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, partialTicks);
    }

    public static void renderWaypointText(String str, Vec3d vec3d, float partialTicks) {
        renderWaypointText(str, vec3d.x, vec3d.y, vec3d.z, partialTicks);
    }

    public static void renderWaypointText(String str, double x, double y, double z, float partialTicks) {
        Entity viewer = mc.getRenderViewEntity();
        if (viewer == null) return;
        GlStateManager.pushMatrix();
        GlStateManager.alphaFunc(516, 0.1f);

        double viewerX = viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * partialTicks;
        double viewerY = viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * partialTicks;
        double viewerZ = viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * partialTicks;

        double distX = x - viewerX;
        double distY = y - viewerY - mc.getRenderViewEntity().getEyeHeight();
        double distZ = z - viewerZ;

        double dist = Math.sqrt(distX * distX + distY * distY + distZ * distZ);

        double renderX;
        double renderY;
        double renderZ;

        if (dist > 12) {
            renderX = distX * 12 / dist + viewerX;
            renderY = distY * 12 / dist + viewerY + mc.getRenderViewEntity().getEyeHeight();
            renderZ = distZ * 12 / dist + viewerZ;
        } else {
            renderX = x;
            renderY = y;
            renderZ = z;
        }

        drawString(str, renderX, renderY, renderZ, Color.WHITE, partialTicks);

        GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0, -0.25f, 0);
        GlStateManager.rotate(-mc.getRenderManager().playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(mc.getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);

        drawString("§e" + Math.round(dist) + "m", renderX, renderY, renderZ, Color.WHITE, partialTicks);

        GlStateManager.popMatrix();
    }

    private static void drawString(String str, double x, double y, double z, Color color, float partialTicks) {
        Entity viewer = mc.getRenderViewEntity();
        if (viewer == null) return;

        double viewerX = x - viewer.lastTickPosX + (x - viewer.posX - (x - viewer.lastTickPosX)) * partialTicks;
        double viewerY = y - viewer.lastTickPosY + (y - viewer.posY - (y - viewer.lastTickPosY)) * partialTicks;
        double viewerZ = z - viewer.lastTickPosZ + (z - viewer.posZ - (z - viewer.lastTickPosZ)) * partialTicks;

        double f1 = 0.0266666688;

        int width = mc.fontRenderer.getStringWidth(str) / 2;

        GlStateManager.pushMatrix();
        GlStateManager.translate(viewerX, viewerY, viewerZ);
        GL11.glNormal3f(0f, 1f, 0f);
        GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f);
        GlStateManager.scale(-f1, -f1, -f1);

        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        GlStateManager.disableTexture2D();
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION_COLOR);
        bufferBuilder.pos(-width - 1, -1, 0.0D).color(0.0F, 0.0F, 0.0F, 0.2F).endVertex();
        bufferBuilder.pos(-width - 1, 8, 0.0D).color(0.0F, 0.0F, 0.0F, 0.2F).endVertex();
        bufferBuilder.pos(width + 1, 8, 0.0D).color(0.0F, 0.0F, 0.0F, 0.2F).endVertex();
        bufferBuilder.pos(width + 1, -1, 0.0D).color(0.0F, 0.0F, 0.0F, 0.2F).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();

        mc.fontRenderer.drawString(str, -width, 0, color.getRGB());

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }

    public static void renderEspBlock(BlockPos blockPos) {
        renderEspBlocks(Collections.singletonList(blockPos));
    }

    public static void renderEspBlocks(List<BlockPos> blocks) {
        List<Vec3d> vectors = new ArrayList<>(blocks.size());

        blocks.forEach(blockPos -> vectors.add(new Vec3d(blockPos)));

        RenderUtils.renderEspVectors(vectors);
    }

    public static void renderEspVectors(List<Vec3d> vectors) {
        vertexBuffer.bindBuffer();
        GL11.glEnableClientState(32884);
        GL11.glVertexPointer(3, 5126, 12, 0L);

        FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(vectors.size() * 3);

        for (Vec3d vec3d : vectors) {
            floatBuffer.put((float) vec3d.x);
            floatBuffer.put((float) vec3d.y);
            floatBuffer.put((float) vec3d.z);
        }

        floatBuffer.flip();

        GL20.glUseProgram(shader.pointer);

        int __result = GL20.glGetUniformLocation(shader.pointer, "positions");
        GL20.glUniform3(__result, floatBuffer);

        GL31.glDrawArraysInstanced(1, 0, vertexCount, vectors.size());

        GL20.glUseProgram(0);

        floatBuffer.clear();

        GL11.glDisableClientState(32884);
        vertexBuffer.unbindBuffer();
    }
}
