package com.tequilacat.kaleidoscope_startale.mixin.client;

import com.github.ysbbbbbb.kaleidoscopecookery.api.client.render.ISoupBaseRender;
import com.github.ysbbbbbb.kaleidoscopecookery.api.recipe.soupbase.ISoupBase;
import com.github.ysbbbbbb.kaleidoscopecookery.blockentity.kitchen.StockpotBlockEntity;
import com.github.ysbbbbbb.kaleidoscopecookery.client.render.block.StockpotBlockEntityRender;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.recipe.StockpotVisuals;
import com.github.ysbbbbbb.kaleidoscopecookery.crafting.soupbase.SoupBaseManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tequilacat.kaleidoscope_startale.blockentity.ObsidianStockpotBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 黑曜石汤锅进入批量模式后，在锅底铺一张下界传送门贴图，并把放进去的每一份汤底各画一层。
 * <p>
 * 每份汤底一层、层高按份数平分成三档（0.13 / 0.22 / 0.38 的三分之一位置），
 * 因此不同种类的汤底会各按自己的材质渲染，能直接看出放了几份。
 */
@Mixin(value = StockpotBlockEntityRender.class, remap = false)
public class StockpotPortalRenderMixin {

    /** 原版传送门贴图。 */
    @Unique
    private static final ResourceLocation PORTAL_TEXTURE = ResourceLocation.withDefaultNamespace("block/nether_portal");

    /** 全亮。 */
    @Unique
    private static final int KST$FULL_LIGHT = 0xF000F0;

    /** 最底层的汤面高度。 */
    @Unique
    private static final float KST$LAYER_BASE = 0.13F;

    /** 每多一份汤底，汤面上升的高度。 */
    @Unique
    private static final float KST$LAYER_STEP = 0.125F;

    /** 传送门贴图铺的范围。 */
    @Unique
    private static final float KST$PORTAL_INSET = 0.245F;

    /** 传送门贴图的高度。 */
    @Unique
    private static final float KST$PORTAL_HEIGHT = 0.13F;

    /** 烹饪中 / 完成时最上层的汤面高度。 */
    @Unique
    private static final float KST$COOKING_HEIGHT = 0.40F;

    /**
     * 在原版渲染之后补画传送门与汤底分层。
     *
     * @param stockpot      汤锅实体
     * @param partialTick   部分刻
     * @param poseStack     姿势栈
     * @param buffer        顶点缓冲
     * @param packedLight   光照
     * @param packedOverlay 覆盖
     * @param ci            回调
     */
    @Inject(method = "render", at = @At("TAIL"), remap = false)
    private void KST$renderBatch(StockpotBlockEntity stockpot, float partialTick, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, int packedOverlay, CallbackInfo ci) {
        if (!(stockpot instanceof ObsidianStockpotBlockEntity obsidian) || !obsidian.isBatchMode()) {
            return;
        }
        List<ResourceLocation> soupBases = obsidian.getBatchSoupBases();
        if (soupBases.isEmpty()) {
            // 还没放汤底
            KST$renderPortal(poseStack, buffer);
            return;
        }
        if (obsidian.hasLid()) {
            // 盖着盖子原版什么都不画，内部也看不见，跳过
            return;
        }
        boolean cooking = obsidian.getStatus() == StockpotBlockEntity.COOKING;
        boolean finished = obsidian.getStatus() == StockpotBlockEntity.FINISHED;
        if (cooking || finished) {
            // 烹饪中 / 完成时的汤底颜色交给森罗物语自己画
            return;
        }
        StockpotVisuals visuals = obsidian.visuals == null ? StockpotVisuals.DEFAULT : obsidian.visuals;

        // 只画一层
        int count = soupBases.size();
        ISoupBase soupBase = SoupBaseManager.getSoupBase(soupBases.get(count - 1));
        if (soupBase == null) {
            return;
        }
        ISoupBaseRender render = soupBase.getRender();
        if (render == null) {
            return;
        }
        float y = KST$LAYER_BASE + (count - 1) * KST$LAYER_STEP;
        render.renderWhenPutIngredient(stockpot, partialTick, poseStack, buffer, packedLight, packedOverlay, y);
    }

    /**
     * 画锅底那层传送门贴图。
     *
     * @param poseStack 姿势栈
     * @param buffer    顶点缓冲
     */
    @Unique
    private static void KST$renderPortal(PoseStack poseStack, MultiBufferSource buffer) {
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(PORTAL_TEXTURE);
        if (sprite == null) {
            return;
        }
        var vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose pose = poseStack.last();
        float min = KST$PORTAL_INSET;
        float max = 1.0F - KST$PORTAL_INSET;
        float y = KST$PORTAL_HEIGHT;
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        vc.addVertex(pose, min, y, min).setColor(255, 255, 255, 255).setUv(u0, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(KST$FULL_LIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose, min, y, max).setColor(255, 255, 255, 255).setUv(u0, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(KST$FULL_LIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose, max, y, max).setColor(255, 255, 255, 255).setUv(u1, v0)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(KST$FULL_LIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose, max, y, min).setColor(255, 255, 255, 255).setUv(u1, v1)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(KST$FULL_LIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
