package com.moddycraft.moddyopti.render;

import com.moddycraft.moddyopti.config.ModdyOptiConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Shared 3D block-model renderer for luminous 2D items (torches, lanterns, campfires, candles, etc.)
 * with full, well-proportioned scale in both first-person and third-person hand views.
 */
public final class Luminous3DItemRenderer {
    private static final int[] EMPTY_TINTS = new int[0];
    private static final RandomSource MODEL_RANDOM = RandomSource.create(42L);
    private static final List<BlockStateModelPart> SCRATCH_PARTS = new ArrayList<>(4);

    private static final Set<Item> LUMINOUS_3D_ITEMS = Set.of(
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

    private Luminous3DItemRenderer() {
    }

    public static boolean isEligible(ItemStack stack) {
        if (!ModdyOptiConfig.get().render3DLuminousItems || stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return LUMINOUS_3D_ITEMS.contains(item) && item instanceof BlockItem;
    }

    /**
     * Renders a well-proportioned 3D block model in first-person hand at a comfortable distance.
     */
    public static boolean renderFirstPerson(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector) {
        if (!isEligible(stack)) {
            return false;
        }
        List<BlockStateModelPart> parts = collectParts((BlockItem) stack.getItem());
        if (parts.isEmpty()) {
            return false;
        }

        boolean isLantern = stack.getItem() == Items.LANTERN || stack.getItem() == Items.SOUL_LANTERN;
        boolean isCampfire = stack.getItem() == Items.CAMPFIRE || stack.getItem() == Items.SOUL_CAMPFIRE;
        float scale = isLantern ? 0.76f : (isCampfire ? 0.62f : 0.90f);

        poseStack.pushPose();
        // Comfortable distance from camera (-Z) with natural held angle
        poseStack.translate(0.0f, -0.05f, -0.14f);
        poseStack.mulPose(Axis.YP.rotationDegrees(15.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(-6.0f));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5f, -0.35f, -0.5f);

        collector.submitBlockModel(
                poseStack,
                RenderTypes.cutoutMovingBlock(),
                parts,
                EMPTY_TINTS,
                LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                0
        );
        poseStack.popPose();
        return true;
    }

    /**
     * Renders a clearly visible, full-sized 3D block model in third-person hand view.
     */
    public static boolean renderThirdPerson(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector) {
        if (!isEligible(stack)) {
            return false;
        }
        List<BlockStateModelPart> parts = collectParts((BlockItem) stack.getItem());
        if (parts.isEmpty()) {
            return false;
        }

        boolean isLantern = stack.getItem() == Items.LANTERN || stack.getItem() == Items.SOUL_LANTERN;
        boolean isCampfire = stack.getItem() == Items.CAMPFIRE || stack.getItem() == Items.SOUL_CAMPFIRE;
        float scale = isLantern ? 0.68f : (isCampfire ? 0.56f : 0.80f);

        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5f, -0.18f, -0.5f);

        collector.submitBlockModel(
                poseStack,
                RenderTypes.cutoutMovingBlock(),
                parts,
                EMPTY_TINTS,
                LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                0
        );
        poseStack.popPose();
        return true;
    }

    private static List<BlockStateModelPart> collectParts(BlockItem blockItem) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getModelManager() == null) {
            return List.of();
        }
        BlockState state = blockItem.getBlock().defaultBlockState();
        BlockStateModel model = mc.getModelManager().getBlockStateModelSet().get(state);
        if (model == null) {
            return List.of();
        }
        SCRATCH_PARTS.clear();
        MODEL_RANDOM.setSeed(42L);
        model.collectParts(MODEL_RANDOM, SCRATCH_PARTS);
        return SCRATCH_PARTS.isEmpty() ? List.of() : List.copyOf(SCRATCH_PARTS);
    }
}
