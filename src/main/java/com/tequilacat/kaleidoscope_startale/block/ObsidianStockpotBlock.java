package com.tequilacat.kaleidoscope_startale.block;

import com.github.ysbbbbbb.kaleidoscopecookery.block.kitchen.StockpotBlock;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.mojang.serialization.MapCodec;
import com.tequilacat.kaleidoscope_startale.blockentity.ObsidianStockpotBlockEntity;
import com.tequilacat.kaleidoscope_startale.init.KSBlockEntityTypes;
import com.tequilacat.kaleidoscope_startale.init.KSItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 黑曜石汤锅。
 * <p>
 * 完全复用森罗物语汤锅的方块实体，因此继承它的全部汤锅烹饪配方；
 * 另外支持用打火石点燃「批量烹饪」模式。
 */
public class ObsidianStockpotBlock extends StockpotBlock {

    /** 批量模式标记。 */
    public static final BooleanProperty BATCH = BooleanProperty.create("batch");

    public ObsidianStockpotBlock() {
        super();
        this.registerDefaultState(this.defaultBlockState().setValue(BATCH, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BATCH);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(properties -> new ObsidianStockpotBlock());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ObsidianStockpotBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> blockEntityType) {
        if (level.isClientSide) {
            return createTickerHelper(blockEntityType, KSBlockEntityTypes.OBSIDIAN_STOCKPOT.get(),
                    (lvl, blockPos, blockState, pot) -> pot.clientTick());
        }
        return createTickerHelper(blockEntityType, KSBlockEntityTypes.OBSIDIAN_STOCKPOT.get(),
                (lvl, blockPos, blockState, pot) -> pot.tick(lvl));
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (hand != InteractionHand.MAIN_HAND) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        // 打火石点燃 / 熄灭批量烹饪
        if (stack.is(Items.FLINT_AND_STEEL)
                && level.getBlockEntity(pos) instanceof ObsidianStockpotBlockEntity stockpot) {
            if (!level.isClientSide) {
                boolean active = stockpot.toggleBatchMode(level);
                player.displayClientMessage(Component.translatable(active
                        ? "message.kaleidoscope_startale.obsidian_stockpot.batch_on"
                        : "message.kaleidoscope_startale.obsidian_stockpot.batch_off"), true);
                if (active) {
                    stack.hurtAndBreak(1, player, player.getEquipmentSlotForItem(stack));
                }
            }
            return ItemInteractionResult.SUCCESS;
        }
        // 盖上黑曜石锅盖
        if (!state.getValue(HAS_LID)
                && stack.is(KSItems.OBSIDIAN_STOCKPOT_LID.get())
                && level.getBlockEntity(pos) instanceof StockpotBlockEntity stockpot) {
            if (!level.isClientSide) {
                stockpot.setLidItem(stack.split(1));
                stockpot.setChanged();
                level.setBlockAndUpdate(pos, state.setValue(HAS_LID, true));
                player.playSound(SoundEvents.LANTERN_PLACE, 0.5F, 0.5F);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder lootParamsBuilder) {
        List<ItemStack> drops = super.getDrops(state, lootParamsBuilder);
        BlockEntity blockEntity = lootParamsBuilder.getOptionalParameter(
                net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof ObsidianStockpotBlockEntity stockpot) {
            for (ItemStack stack : stockpot.getInputs()) {
                if (!stack.isEmpty()) {
                    drops.add(stack.copy());
                }
            }
        }
        return drops;
    }
}
