package com.tequilacat.kaleidoscope_startale.blockentity;

import com.github.ysbbbbbb.kaleidoscopecookery.api.blockentity.IStockpot;
import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.github.ysbbbbbb.kaleidoscopecookery.util.ItemUtils;
import com.tequilacat.kaleidoscope_startale.block.ObsidianStockpotBlock;
import com.tequilacat.kaleidoscope_startale.init.KSBlockEntityTypes;
import com.tequilacat.kaleidoscope_startale.mixin.StockpotBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * 黑曜石汤锅的方块实体。
 */
public class ObsidianStockpotBlockEntity extends StockpotBlockEntity {

    private static final String BATCH_SOUP_BASES = "KsBatchSoupBases";

    /** 批量模式下最多记录的汤底份数，同时也是可叠加渲染的汤底层数。 */
    public static final int BATCH_PORTIONS = 3;

    /** 依次放入的汤底，最后一个是当前生效的那份。 */
    private final List<ResourceLocation> batchSoupBases = new ArrayList<>();

    public ObsidianStockpotBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return KSBlockEntityTypes.OBSIDIAN_STOCKPOT.get();
    }

    @Override
    public int getTakeoutCount() {
        if (this.level != null && this.level.isClientSide && this.isBatchMode()) {
            int max = Math.min(this.getResult().getCount(), MAX_TAKEOUT_COUNT);
            return Math.max(1, max);
        }
        return super.getTakeoutCount();
    }

    public boolean isBatchMode() {
        BlockState state = this.getBlockState();
        return state.hasProperty(ObsidianStockpotBlock.BATCH) && state.getValue(ObsidianStockpotBlock.BATCH);
    }

    public List<ResourceLocation> getBatchSoupBases() {
        return this.batchSoupBases;
    }

    public boolean toggleBatchMode(Level level) {
        boolean active = !this.isBatchMode();
        if (!active) {
            this.batchSoupBases.clear();
        }
        level.setBlockAndUpdate(this.worldPosition, this.getBlockState()
                .setValue(ObsidianStockpotBlock.BATCH, active));
        level.playSound(null, this.worldPosition, active
                ? SoundEvents.PORTAL_TRIGGER : SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.1F);
        this.refresh();
        return active;
    }

    private ResourceLocation findSoupBaseId(ItemStack stack) {
        for (var entry : SoupBaseManager.getAllSoupBases().entrySet()) {
            ISoupBase soupBase = entry.getValue();
            if (soupBase.isSoupBase(stack)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private ResourceLocation currentSoupBase() {
        return this.batchSoupBases.isEmpty() ? null : this.batchSoupBases.get(this.batchSoupBases.size() - 1);
    }

    @Override
    public boolean addSoupBase(Level level, LivingEntity user, ItemStack bucket) {
        if (!this.isBatchMode()) {
            return super.addSoupBase(level, user, bucket);
        }
        if (this.hasLid() || this.batchSoupBases.size() >= BATCH_PORTIONS) {
            return false;
        }
        ResourceLocation soupBaseId = this.findSoupBaseId(bucket);
        if (soupBaseId == null) {
            return false;
        }
        this.setStatus(IStockpot.PUT_SOUP_BASE);
        boolean added = super.addSoupBase(level, user, bucket);
        if (!added) {
            this.setStatus(IStockpot.PUT_INGREDIENT);
            return false;
        }
        this.batchSoupBases.add(soupBaseId);
        ((StockpotBlockEntityAccessor) this).KST$setSoupBaseId(soupBaseId);
        this.setStatus(IStockpot.PUT_INGREDIENT);
        this.refresh();
        return true;
    }

    @Override
    public boolean removeSoupBase(Level level, LivingEntity user, ItemStack bucket) {
        if (!this.isBatchMode()) {
            return super.removeSoupBase(level, user, bucket);
        }
        if (this.batchSoupBases.isEmpty() || this.hasLid() || !this.isEmpty()
                || this.getStatus() != IStockpot.PUT_INGREDIENT) {
            return false;
        }
        // 走原版逻辑
        if (!super.removeSoupBase(level, user, bucket)) {
            return false;
        }
        this.batchSoupBases.remove(this.batchSoupBases.size() - 1);
        ResourceLocation remaining = this.currentSoupBase();
        if (remaining == null) {
            this.setStatus(IStockpot.PUT_SOUP_BASE);
        } else {
            this.setStatus(IStockpot.PUT_INGREDIENT);
            ((StockpotBlockEntityAccessor) this).KST$setSoupBaseId(remaining);
        }
        this.refresh();
        return true;
    }

    @Override
    public boolean addIngredient(Level level, LivingEntity user, ItemStack itemStack) {
        if (!this.isBatchMode() || !user.isShiftKeyDown()) {
            return super.addIngredient(level, user, itemStack);
        }
        // 潜行右键：一次把手里这一叠按需要塞进原料槽
        boolean added = false;
        int guard = itemStack.getCount();
        while (guard-- > 0 && !itemStack.isEmpty()) {
            if (!super.addIngredient(level, user, itemStack)) {
                break;
            }
            added = true;
        }
        return added;
    }

    @Override
    public void tick(Level level) {
        super.tick(level);
        if (level.isClientSide || !this.isBatchMode()) {
            return;
        }
        if (level.getGameTime() % 60L == 0L) {
            level.playSound(null, this.worldPosition, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.25F, 1.4F);
        }
        // 取完成品后原版会退回「等待放汤底」，批量模式下汤底还在，直接恢复成可以放食材的状态
        if (this.getStatus() == IStockpot.PUT_SOUP_BASE) {
            ResourceLocation soupBase = this.currentSoupBase();
            if (soupBase != null) {
                this.setStatus(IStockpot.PUT_INGREDIENT);
                ((StockpotBlockEntityAccessor) this).KST$setSoupBaseId(soupBase);
                this.refresh();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        for (ResourceLocation id : this.batchSoupBases) {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", id.toString());
            list.add(entry);
        }
        tag.put(BATCH_SOUP_BASES, list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.batchSoupBases.clear();
        ListTag list = tag.getList(BATCH_SOUP_BASES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size() && i < BATCH_PORTIONS; i++) {
            String id = list.getCompound(i).getString("id");
            if (!id.isEmpty()) {
                this.batchSoupBases.add(ResourceLocation.parse(id));
            }
        }
    }

    /**
     * 把背包里还剩下的食材还给玩家。
     *
     * @param level 所在的 level
     * @param user  玩家
     */
    public void clearBatch(Level level, LivingEntity user) {
        this.batchSoupBases.clear();
        if (!this.isEmpty()) {
            for (ItemStack stack : this.getInputs()) {
                if (!stack.isEmpty()) {
                    ItemUtils.getItemToLivingEntity(user, stack.copy());
                }
            }
            this.getInputs().clear();
        }
        this.setStatus(IStockpot.PUT_SOUP_BASE);
        ((StockpotBlockEntityAccessor) this).KST$setSoupBaseId(ResourceLocation.withDefaultNamespace("empty"));
        this.refresh();
    }
}
