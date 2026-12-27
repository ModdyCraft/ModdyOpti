package com.moddycraft.moddyopti.mixin;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Renders 2D luminous block items (torches, lanterns, campfires, candles, etc.)
 * as their actual 3D block models when held in the player's hand.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {

    @Unique
    private static final int[] MODDY_EMPTY_TINTS = new int[0];

    @Unique
    private static final RandomSource MODDY_MODEL_RANDOM = RandomSource.create(42L);

    @Unique
    private static final List<BlockStateModelPart> MODDY_SCRATCH_PARTS = new ArrayList<>(4);

    @Unique
    private static final Set<Item> MODDY_3D_LUMINOUS_ITEMS = Set.of(
            Items.TORCH,
            Items.SOUL_TORCH,
            Items.REDSTONE_TORCH,
            Items.LANTERN,
            Items.SOUL_LANTERN,
            Items.CAMPFIRE,
            Items.SOUL_CAMPFIRE,
            Items.END_ROD,
            Items.SEA_PICKLE,
            Items.AMETHYST_CLUSTER,
            Items.CANDLE,
            Items.WHITE_CANDLE,
            Items.ORANGE_CANDLE,
            Items.RED_CANDLE,
            Items.YELLOW_CANDLE
    );

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void moddyopti$renderLuminousItemAs3DBlock(
            LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext,
            PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight,
            CallbackInfo ci) {
        if (!ModdyOptiConfig.get().render3DLuminousItems || stack.isEmpty()) {
            return;
        }
        Item item = stack.getItem();
        if (!MODDY_3D_LUMINOUS_ITEMS.contains(item) || !(item instanceof BlockItem blockItem)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.getModelManager() == null) {
            return;
        }

        BlockState state = blockItem.getBlock().defaultBlockState();
        BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(state);
        if (model == null) {
            return;
        }

        MODDY_SCRATCH_PARTS.clear();
        MODDY_MODEL_RANDOM.setSeed(42L);
        model.collectParts(MODDY_MODEL_RANDOM, MODDY_SCRATCH_PARTS);
        if (MODDY_SCRATCH_PARTS.isEmpty()) {
            return;
        }

        poseStack.pushPose();
        // Scale & center the 3D block model cleanly in first-person / third-person hand
        float scale = (item == Items.LANTERN || item == Items.SOUL_LANTERN) ? 0.65f : 0.78f;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5f, -0.42f, -0.5f);

        submitNodeCollector.submitBlockModel(
                poseStack,
                RenderTypes.cutoutMovingBlock(),
                List.copyOf(MODDY_SCRATCH_PARTS),
                MODDY_EMPTY_TINTS,
                LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                0
        );
        poseStack.popPose();
        ci.cancel();
    }
}
