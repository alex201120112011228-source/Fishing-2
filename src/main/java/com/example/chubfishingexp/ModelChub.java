package com.example.chubfishingexp;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public class ModelChub extends ModelBase {
    public final ModelRenderer bodyFront;
    public final ModelRenderer head;
    public final ModelRenderer bodyBack;
    public final ModelRenderer tailFin;
    public final ModelRenderer dorsalFin;
    public final ModelRenderer analFin;
    public final ModelRenderer pectoralLeft;
    public final ModelRenderer pectoralRight;
    public final ModelRenderer pelvicLeft;
    public final ModelRenderer pelvicRight;

    public ModelChub() {
        textureWidth = 64;
        textureHeight = 32;

        bodyFront = new ModelRenderer(this, 0, 0);
        bodyFront.setRotationPoint(0.0F, 0.0F, -2.0F);
        bodyFront.addBox(-2.0F, -2.5F, -3.0F, 4, 5, 8, 0.0F);

        head = new ModelRenderer(this, 24, 0);
        head.setRotationPoint(0.0F, 0.2F, -3.0F);
        head.addBox(-2.0F, -2.0F, -3.5F, 4, 4, 4, 0.0F);
        bodyFront.addChild(head);

        bodyBack = new ModelRenderer(this, 0, 13);
        bodyBack.setRotationPoint(0.0F, 0.0F, 5.0F);
        bodyBack.addBox(-1.5F, -2.0F, 0.0F, 3, 4, 6, 0.0F);
        bodyFront.addChild(bodyBack);

        tailFin = new ModelRenderer(this, 20, 12);
        tailFin.setRotationPoint(0.0F, 0.0F, 6.0F);
        tailFin.addBox(-0.5F, -2.5F, 0.0F, 1, 5, 5, 0.0F);
        bodyBack.addChild(tailFin);

        dorsalFin = new ModelRenderer(this, 32, 10);
        dorsalFin.setRotationPoint(0.0F, -2.5F, 1.0F);
        dorsalFin.addBox(-0.5F, -3.0F, 0.0F, 1, 3, 4, 0.0F);
        bodyFront.addChild(dorsalFin);

        analFin = new ModelRenderer(this, 32, 17);
        analFin.setRotationPoint(0.0F, 2.0F, 2.0F);
        analFin.addBox(-0.5F, 0.0F, 0.0F, 1, 2, 3, 0.0F);
        bodyBack.addChild(analFin);

        pectoralLeft = new ModelRenderer(this, 40, 0);
        pectoralLeft.setRotationPoint(2.0F, 1.5F, -1.5F);
        pectoralLeft.addBox(0.0F, 0.0F, 0.0F, 3, 1, 2, 0.0F);
        setRotation(pectoralLeft, -0.2F, -0.4F, 0.6F);
        bodyFront.addChild(pectoralLeft);

        pectoralRight = new ModelRenderer(this, 40, 4);
        pectoralRight.setRotationPoint(-2.0F, 1.5F, -1.5F);
        pectoralRight.addBox(-3.0F, 0.0F, 0.0F, 3, 1, 2, 0.0F);
        setRotation(pectoralRight, -0.2F, 0.4F, -0.6F);
        bodyFront.addChild(pectoralRight);

        pelvicLeft = new ModelRenderer(this, 40, 8);
        pelvicLeft.setRotationPoint(1.5F, 2.5F, 2.5F);
        pelvicLeft.addBox(0.0F, 0.0F, 0.0F, 2, 1, 2, 0.0F);
        setRotation(pelvicLeft, -0.3F, -0.3F, 0.8F);
        bodyFront.addChild(pelvicLeft);

        pelvicRight = new ModelRenderer(this, 40, 12);
        pelvicRight.setRotationPoint(-1.5F, 2.5F, 2.5F);
        pelvicRight.addBox(-2.0F, 0.0F, 0.0F, 2, 1, 2, 0.0F);
        setRotation(pelvicRight, -0.3F, 0.3F, -0.8F);
        bodyFront.addChild(pelvicRight);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);
        bodyFront.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scaleFactor, Entity entity) {
        float speed = entity.isInWater() ? 0.6F : 1.5F;
        float degree = entity.isInWater() ? 0.15F : 0.45F;
        float baseWave = MathHelper.sin(ageInTicks * speed);
        float delayedWave = MathHelper.sin(ageInTicks * speed - 1.2F);

        bodyFront.rotateAngleY = baseWave * degree * 0.4F;
        head.rotateAngleY = -baseWave * degree * 0.25F;
        bodyBack.rotateAngleY = baseWave * degree * 1.1F;
        tailFin.rotateAngleY = delayedWave * degree * 1.6F;

        float finWave = MathHelper.cos(ageInTicks * speed * 0.8F) * 0.25F;
        pectoralLeft.rotateAngleY = -0.4F + finWave;
        pectoralRight.rotateAngleY = 0.4F - finWave;
        pelvicLeft.rotateAngleZ = 0.8F + finWave * 0.4F;
        pelvicRight.rotateAngleZ = -0.8F - finWave * 0.4F;
    }

    private static void setRotation(ModelRenderer model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }
}
