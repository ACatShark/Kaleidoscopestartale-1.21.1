package com.tequilacat.kaleidoscope_startale.event;

import com.tequilacat.kaleidoscope_startale.KaleidoscopeStartale;
import com.tequilacat.kaleidoscope_startale.init.KSItems;
import com.tequilacat.kaleidoscope_startale.item.ObsidianStockpotLidItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/**
 * 黑曜石汤锅盖的格挡事件。
 *
 * <p>
 * 挡住不超过设定的伤害时，把盾牌耐久损耗清零。
 */
@EventBusSubscriber(modid = KaleidoscopeStartale.MODID)
public class ObsidianStockpotLidEvents {

    /**
     * 格挡伤害较小时免除耐久损耗。
     *
     * @param event 生物格挡事件
     */
    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!event.getBlocked()) {
            return;
        }
        ItemStack using = event.getEntity().getUseItem();
        if (!using.is(KSItems.OBSIDIAN_STOCKPOT_LID.get())) {
            return;
        }
        if (event.getBlockedDamage() <= ObsidianStockpotLidItem.FREE_BLOCK_DAMAGE) {
            event.setShieldDamage(0.0F);
        }
    }
}
