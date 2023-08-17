package rosegold.dankclient.utils;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public class DrawUtils {
    private static final Tessellator tessellator = Tessellator.getInstance();
    private static final BufferBuilder bufferBuilder = tessellator.getBuffer();
    private static long timestamp;

    public static void drawRectAbsolute(double left, double top, double right, double bottom, int color) {
        if (left < right) {
            double savedLeft = left;
            left = right;
            right = savedLeft;
        }
        if (top < bottom) {
            double savedTop = top;
            top = bottom;
            bottom = savedTop;
        }
        drawRectInternal(left, top, right - left, bottom - top, color);
    }

    private static void drawRectInternal(double x, double y, double w, double h, int color) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        bufferBuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        GlStateManager.color(getRed(color) / 255f, getGreen(color) / 255f, getBlue(color) / 255f, getAlpha(color) / 255f);

        if (System.currentTimeMillis() - timestamp > 1000) {
            timestamp = System.currentTimeMillis();
        }

        addQuadVertices(x, y, w, h, color);

        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawRectOutline(float x, float y, int w, int h, int thickness, int color) {
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        bufferBuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        GlStateManager.color(getRed(color) / 255f, getGreen(color) / 255f, getBlue(color) / 255f, getAlpha(color) / 255f);

        addQuadVertices(x - thickness, y, thickness, h, color);
        addQuadVertices(x - thickness, y - thickness, w + thickness * 2, thickness, color);
        addQuadVertices(x + w, y, thickness, h, color);
        addQuadVertices(x - thickness, y + h, w + thickness * 2, thickness, color);

        tessellator.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawCircle(double x, double y, double radius, int segments) {
        double TWICE_PI = Math.PI*2;

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        bufferBuilder.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION);
        bufferBuilder.pos(x, y, 0).endVertex();

        for(int i = 0; i <= segments; i++) {
            double angle = (TWICE_PI * i / segments) + Math.toRadians(180);
            bufferBuilder.pos(x + Math.sin(angle) * radius, y + Math.cos(angle) * radius, 0).endVertex();
        }
        tessellator.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void addQuadVertices(double x, double y, double w, double h, int color) {
        addQuadVerticesAbsolute(x, y, x + w, y + h, color);
    }

    private static void addQuadVerticesAbsolute(double left, double top, double right, double bottom, int color) {
        bufferBuilder.pos(left, bottom, 0).endVertex();
        bufferBuilder.pos(right, bottom, 0).endVertex();
        bufferBuilder.pos(right, top, 0).endVertex();
        bufferBuilder.pos(left, top, 0).endVertex();
    }

//    private static void addVertex(double x, double y, int color) {
//        if (color.drawMulticolorManually()) {
//            int colorInt = color.getColorAtPosition((float) x, (float) y);
//            worldRenderer.pos(x, y, 0).color(ColorUtils.getRed(colorInt), ColorUtils.getGreen(colorInt), ColorUtils.getBlue(colorInt), ColorUtils.getAlpha(colorInt)).endVertex();
//        } else {
//            worldRenderer.pos(x, y,0).endVertex();
//        }
//    }

    public static int getRed(int color) {
        return color >> 16 & 0xFF;
    }

    public static int getGreen(int color) {
        return color >> 8 & 0xFF;
    }

    public static int getBlue(int color) {
        return color & 0xFF;
    }

    public static int getAlpha(int color) {
        return color >> 24 & 0xFF;
    }
}
