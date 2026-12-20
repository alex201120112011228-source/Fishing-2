package com.example.chubfishingexp.client;

import com.example.chubfishingexp.ChubFishingExpansionMod;
import com.example.chubfishingexp.client.models.ChubFishingHdModelsSuite;
import com.example.chubfishingexp.entity.EntityIzhPlaneta2;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public class RenderIzhPlaneta2 extends Render<EntityIzhPlaneta2> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            ChubFishingExpansionMod.MOD_ID, "textures/entity/izh_planeta_2_sidecar.png");
    private final ChubFishingHdModelsSuite.ModelIzhPlaneta2SidecarHd model =
            new ChubFishingHdModelsSuite.ModelIzhPlaneta2SidecarHd();

    public RenderIzhPlaneta2(RenderManager manager) {
        super(manager);
        shadowSize = 0.75F;
    }

    @Override
    public void doRender(EntityIzhPlaneta2 entity, double x, double y, double z,
                         float yaw, float partialTicks) {
        bindEntityTexture(entity);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + 0.28F, (float) z);
        GlStateManager.rotate(90.0F - yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(1.0F, 1.0F, 1.0F);
        float wheel = entity.ticksExisted + partialTicks;
        float vibration = entity.isRunning()
                ? (float) Math.sin(wheel * 0.5F) * 0.012F : 0.0F;
        model.renderAnimated(entity, wheel * 0.18F, 0.0F, vibration, true, 0.075F);
        GlStateManager.popMatrix();
        super.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityIzhPlaneta2 entity) {
        return TEXTURE;
    }
}
