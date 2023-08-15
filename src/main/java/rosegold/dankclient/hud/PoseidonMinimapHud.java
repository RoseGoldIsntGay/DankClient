package rosegold.dankclient.hud;

import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.mixin.accessors.IEntityPlayerSP;
import rosegold.dankclient.utils.DrawUtils;
import rosegold.dankclient.utils.RotationUtils;

import java.awt.*;

public class PoseidonMinimapHud extends Hud {
    private final ResourceLocation TEXTURE_MAP_ICONS = new ResourceLocation("textures/map/map_icons.png");
    private static final Tessellator tessellator = Tessellator.getInstance();
    private static final BufferBuilder bufferBuilder = tessellator.getBuffer();
    private static long timestamp;

    @Override
    protected void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        GlStateManager.pushMatrix();

        GL11.glEnable(GL11.GL_SCISSOR_TEST);

        GL11.glScissor(
                Math.round(x),
                Math.round(y),
                Math.round(getWidth(scale, example)),
                Math.round(getHeight(scale, example))
        );

        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        DrawUtils.drawRectAbsolute(x, y, x + getWidth(scale, example), y + getHeight(scale, example), new Color(139, 69, 19).getRGB());
        DrawUtils.drawRectOutline(x, y, (int) getWidth(scale, example), (int) getHeight(scale, example), 1, new Color(0, 0, 0).getRGB());
        GlStateManager.color(1, 1, 1, 1);
        // GL11.glEnable(GL11.GL_SCISSOR_TEST);

        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.enableAlpha();
        GlStateManager.color(1, 1, 1, 1);

        Vec2f location = getPlayerLocation();
        DankClient.mc.getTextureManager().bindTexture(TEXTURE_MAP_ICONS);
        GlStateManager.translate(x + location.x * getWidth(scale, example), y + location.y * getHeight(scale, example), -0.02f);
        GlStateManager.rotate((getPlayerRotation() * 360) / 16.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.scale(4.0f, 4.0f, 3.0f);

        byte b = (byte) (location.x == 0 || location.y == 0 || location.x == 1 || location.y == 1 ? 6 : 0);

        float g = (float)(b % 4) / 4.0f;
        float h = (float)(b / 4) / 4.0f;
        float l = (float)(b % 4 + 1) / 4.0f;
        float m = (float)(b / 4 + 1) / 4.0f;

        GlStateManager.color(0, 1, 0, 1);
        bufferBuilder.begin(7, DefaultVertexFormats.POSITION_TEX);
        bufferBuilder.pos(-1, 1, 0).tex(g, h).endVertex();
        bufferBuilder.pos(1, 1, 0).tex(l, h).endVertex();
        bufferBuilder.pos(1, -1, 0).tex(l, m).endVertex();
        bufferBuilder.pos(-1, -1, 0).tex(g, m).endVertex();
        tessellator.draw();

        GlStateManager.popMatrix();

        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.disableBlend();
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return 156 * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return 156 * scale;
    }

    private Vec2f getPlayerLocation() {
        Vec3d location = DankClient.mc.player.getPositionEyes(1);

        return new Vec2f(MathHelper.clamp((float) ((location.x + 70) / 140), 0, 1), MathHelper.clamp((float) ((location.z + 70) / 140), 0, 1));
    }

    private float getPlayerRotation() {
        return RotationUtils.wrapAngleTo180(((IEntityPlayerSP) DankClient.mc.player).getLastReportedYaw()) / 360F * 16F;
    }

}
