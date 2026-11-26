package com.tequilacat.kaleidoscope_startale.mixin;

import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 汤锅方块实体的访问器。
 * <p>
 * 通过 Mixin 访问器暴露汤锅方块实体的私有字段，
 * 供其他 Mixin 直接设置外带次数与汤底标识。
 */
@Mixin(StockpotBlockEntity.class)
public interface StockpotBlockEntityAccessor {

    /**
     * 设置外带次数。
     *
     * @param count 外带次数
     */
    @Accessor("takeoutCount")
    void KST$setTakeoutCount(int count);

    /**
     * 设置汤底标识。
     *
     * @param soupBaseId 汤底标识
     */
    @Accessor("soupBaseId")
    void KST$setSoupBaseId(ResourceLocation soupBaseId);
}