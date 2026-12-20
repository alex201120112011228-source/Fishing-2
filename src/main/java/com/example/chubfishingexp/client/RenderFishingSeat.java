package com.example.chubfishingexp.client;

import com.example.chubfishingexp.entity.EntityFishingSeat;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class RenderFishingSeat extends Render<EntityFishingSeat> {
    private final SeatModel model = new SeatModel();

    public RenderFishingSeat(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntityFishingSeat entity, double x, double y, double z,
                         float yaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + 0.8F, (float) z);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        model.render(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityFishingSeat entity) {
        return null;
    }

    private static final class SeatModel extends ModelBase {
        private final ModelRenderer seat;
        private final ModelRenderer back;
        private final ModelRenderer legL;
        private final ModelRenderer legR;

        private SeatModel() {
            seat = new ModelRenderer(this, 0, 0);
            seat.addBox(-5.0F, -1.0F, -5.0F, 10, 2, 10);
            back = new ModelRenderer(this, 0, 14);
            back.setRotationPoint(0.0F, -1.0F, 4.0F);
            back.addBox(-5.0F, -9.0F, -1.0F, 10, 9, 2);
            seat.addChild(back);
            legL = new ModelRenderer(this, 24, 0);
            legL.setRotationPoint(-4.0F, 0.0F, -3.0F);
            legL.addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2);
            legL.rotateAngleZ = -0.12F;
            seat.addChild(legL);
            legR = new ModelRenderer(this, 24, 0);
            legR.setRotationPoint(4.0F, 0.0F, 3.0F);
            legR.addBox(-1.0F, 0.0F, -1.0F, 2, 9, 2);
            legR.rotateAngleZ = 0.12F;
            seat.addChild(legR);
        }
    }
}
