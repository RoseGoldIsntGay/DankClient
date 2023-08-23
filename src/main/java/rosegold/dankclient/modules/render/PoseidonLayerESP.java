package rosegold.dankclient.modules.render;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.ChunkLoadEvent;
import rosegold.dankclient.events.RenderLivingEntityEvent;
import rosegold.dankclient.utils.RenderUtils;

import java.awt.*;
import java.util.HashSet;

public class PoseidonLayerESP {
    private Entity goldBlockArmorStand;
    public final HashSet<Entity> checked = new HashSet<>();
    private final HashSet<BlockPos> loadedBarriers = new HashSet<>();
    private final HashSet<BlockPos> unloadedBarriers = new HashSet<>();

    @SubscribeEvent
    public void onRenderEntity(RenderLivingEntityEvent event) {
        if (!DankClientConfig.poseidonLayerESP) return;
        if (checked.contains(event.entity)) return;
        if (event.entity instanceof EntityArmorStand) {
            EntityArmorStand entityArmorStand = (EntityArmorStand) event.entity;
            if (matchHeldItem(entityArmorStand, Item.getItemFromBlock(Blocks.GOLD_BLOCK))) {
                goldBlockArmorStand = event.entity;
            }
        }

        checked.add(event.entity);
    }

    @SubscribeEvent
    public void cancelRendering(RenderLivingEvent.Pre<? extends EntityLivingBase> event) {
        if (!DankClientConfig.poseidonLayerESP) return;
        if (!DankClientConfig.poseidonLayerESPRemoveNonGoldArmorStands) return;
        if (event.getEntity() instanceof EntityArmorStand) {
            EntityArmorStand entityArmorStand = (EntityArmorStand) event.getEntity();
            if (matchHeldItem(entityArmorStand, Item.getItemFromBlock(Blocks.REDSTONE_BLOCK), Item.getItemFromBlock(Blocks.EMERALD_BLOCK), Item.getItemFromBlock(Blocks.SEA_LANTERN))) {
                DankClient.mc.world.removeEntityFromWorld(entityArmorStand.getEntityId());
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (DankClient.mc.player == null) return;
        if (DankClient.mc.world == null) return;
        if (!DankClientConfig.poseidonLayerESP) return;
        if (DankClient.mc.player.ticksExisted % 5 == 0) {
            if (goldBlockArmorStand != null) {
                if (!DankClient.mc.world.loadedEntityList.contains(goldBlockArmorStand)) {
                    goldBlockArmorStand = null;
                }
            }

            checked.clear();
        }
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!DankClientConfig.poseidonLayerESP) return;

        Chunk chunk = event.getChunk();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (chunk.x * 16 + x < 71 && chunk.x * 16 + x > -71) {
                    if (chunk.z * 16 + z < 71 && chunk.z * 16 + z > -71) {
                        if (chunk.getBlockState(x, 138, z).getBlock() == Blocks.BARRIER) {
                            loadedBarriers.add(new BlockPos(chunk.x * 16 + x, 138, chunk.z * 16 + z));
                        }
                    }
                }
            }
        }

        unloadedBarriers.removeAll(loadedBarriers);
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Unload event) {
        if (!DankClientConfig.poseidonLayerESP) return;

        loadedBarriers.forEach(blockPos -> {
            if (blockPos.getX() >= event.getChunk().x * 16 && blockPos.getX() < event.getChunk().x * 16 + 16) {
                if (blockPos.getZ() >= event.getChunk().z * 16 && blockPos.getZ() < event.getChunk().z * 16 + 16) {
                    unloadedBarriers.add(blockPos);
                }
            }
        });

        loadedBarriers.removeAll(unloadedBarriers);
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        if (!DankClientConfig.poseidonLayerESP) return;
        if (goldBlockArmorStand != null) {
            RenderUtils.renderTracer(goldBlockArmorStand, Color.ORANGE, event.getPartialTicks());
        }
    }

    private boolean matchHeldItem(EntityArmorStand entity, Item... items) {
        ItemStack heldItemStack = entity.getHeldItemMainhand();

        if (heldItemStack != null) {
            for (Item item : items) {
                if (heldItemStack.getItem() == item) return true;
            }
        }

        return false;
    }
}
