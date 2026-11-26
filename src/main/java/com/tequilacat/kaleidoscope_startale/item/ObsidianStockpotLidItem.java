package com.tequilacat.kaleidoscope_startale.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 黑曜石汤锅盖。
 */
public class ObsidianStockpotLidItem extends ShieldItem {

    /** 耐久值。 */
    public static final int DURABILITY = 360;
    /** 格挡伤害不超过这个值时不消耗耐久。 */
    public static final float FREE_BLOCK_DAMAGE = 9.0F;

    public ObsidianStockpotLidItem() {
        super(new Item.Properties().durability(DURABILITY));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.kaleidoscope_startale.obsidian_stockpot_lid")
                .withStyle(ChatFormatting.GRAY));
    }
}
