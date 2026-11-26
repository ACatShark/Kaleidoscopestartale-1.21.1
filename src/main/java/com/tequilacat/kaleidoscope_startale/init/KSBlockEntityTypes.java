package com.tequilacat.kaleidoscope_startale.init;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModBlocks;
import com.tequilacat.kaleidoscope_startale.KaleidoscopeStartale;
import com.tequilacat.kaleidoscope_startale.blockentity.ObsidianStockpotBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = KaleidoscopeStartale.MODID)
public interface KSBlockEntityTypes {
    DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, KaleidoscopeStartale.MODID);

    /** 黑曜石汤锅 */
    DeferredHolder<BlockEntityType<?>, BlockEntityType<ObsidianStockpotBlockEntity>> OBSIDIAN_STOCKPOT = BLOCK_ENTITY_TYPES.register("obsidian_stockpot",
            () -> BlockEntityType.Builder.of(ObsidianStockpotBlockEntity::new, KSBlocks.OBSIDIAN_STOCKPOT.get()).build(null));

    static void register(IEventBus bus) {
        BLOCK_ENTITY_TYPES.register(bus);
    }

    @SubscribeEvent
    static void addValidBlocks(BlockEntityTypeAddBlocksEvent event) {
        event.modify(
                ModBlocks.DRINK_BE.get(),
                KSBlocks.ANCIENT_FRUIT_WINE.get(),
                KSBlocks.REFRESHING_BEER.get(),
                KSBlocks.YANJING_U7.get(),
                KSBlocks.GRAPE_FLAVORED_WINE.get(),
                KSBlocks.JOJA_COLA.get(),
                KSBlocks.RED_EYE_WINE.get(),
                KSBlocks.RHUBARB_JAM.get()
        );
    }
}
