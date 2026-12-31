package com.example.titanarms;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class ScytheRenderer extends EntityRenderer<ThrownScythe> {
    private final ItemRenderer items;

    public ScytheRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(ThrownScythe e, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees((e.tickCount + partial) * 45));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(1.8f, 1.8f, 1.8f);
        items.renderStatic(new ItemStack(TitanArms.SCYTHE.get()), ItemDisplayContext.NONE,
                light, OverlayTexture.NO_OVERLAY, pose, buffer, e.level(), e.getId());
        pose.popPose();
        super.render(e, yaw, partial, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownScythe e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
