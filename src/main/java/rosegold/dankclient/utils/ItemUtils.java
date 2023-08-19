package rosegold.dankclient.utils;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagList;

public class ItemUtils {
    public static String getItemLore(ItemStack itemStack, int index) {
        if (itemStack.hasTagCompound()) {
            return itemStack.getTagCompound().getCompoundTag("display").getTagList("Lore", 8).getStringTagAt(index);
        }
        return null;
    }

    public static String[] getItemLore(ItemStack itemStack) {
        if (itemStack.hasTagCompound()) {
            NBTTagList nbtTagList = itemStack.getTagCompound().getCompoundTag("display").getTagList("Lore", 8);

            if (nbtTagList != null && nbtTagList.tagCount() > 0) {
                String[] lore = new String[nbtTagList.tagCount()];

                for (int i = 0; i < nbtTagList.tagCount(); i++) {
                    lore[i] = nbtTagList.getStringTagAt(i);
                }

                return lore;
            }
        }
        return new String[0];
    }
}
