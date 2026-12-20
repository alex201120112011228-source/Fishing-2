package com.example.chubfishingexp.client;

import com.example.chubfishingexp.entity.EntityRodRest;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class RenderRodRest extends Render<EntityRodRest> {
    private final RodRestModel model = new RodRestModel();

    public RenderRodRest(RenderManager manager) {
        super(manager);
        shadowSize = 0.25F;
    }

    @Override
    public void doRender(EntityRodRest entity, double x, double y, double z,
                         float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + 1.35F, (float) z);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        model.render(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        ItemStack rod = entity.getStoredRod();
        if (!rod.isEmpty()) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(-62.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(-0.65F, 0.25F, 0.0F);
            Minecraft.getMinecraft().getRenderItem().renderItem(
                    rod, net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.GROUND);
            GlStateManager.popMatrix();
        }
        GlStateManager.popMatrix();
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityRodRest entity) {
        return null;
    }

    private static final class RodRestModel extends ModelBase {
        private final ModelRenderer pole;
        private final ModelRenderer fork;
        private final ModelRenderer cross;

        private RodRestModel() {
            pole = new ModelRenderer(this, 0, 0);
            pole.addBox(-1.0F, -20.0F, -1.0F, 2, 20, 2);
            fork = new ModelRenderer(this, 8, 0);
            fork.setRotationPoint(0.0F, -20.0F, 0.0F);
            fork.addBox(-4.0F, -2.0F, -1.0F, 8, 2, 2);
            cross = new ModelRenderer(this, 8, 4);
            cross.setRotationPoint(-3.0F, -1.0F, 0.0F);
            cross.addBox(-1.0F, -5.0F, -1.0F, 2, 6, 2);
            fork.addChild(cross);
            pole.addChild(fork);
        }
    }
}
