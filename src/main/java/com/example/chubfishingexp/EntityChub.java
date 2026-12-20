package com.example.chubfishingexp;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityChub extends EntityWaterMob {
    public EntityChub(World world) {
        super(world);
        setSize(0.8F, 0.5F);
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIWatchClosest(this, EntityPlayer.class, 6.0F));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(6.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.6D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && isInWater() && ticksExisted % 14 == 0) {
            world.spawnParticle(EnumParticleTypes.WATER_BUBBLE,
                    posX - Math.sin(Math.toRadians(rotationYaw)) * 0.35D,
                    posY + 0.25D,
                    posZ + Math.cos(Math.toRadians(rotationYaw)) * 0.35D,
                    0.0D, 0.025D, 0.0D);
        }
        if (!world.isRemote && isInWater()) {
            if (motionX * motionX + motionZ * motionZ < 0.004D) {
                float angle = rand.nextFloat() * 6.28318F;
                motionX += Math.cos(angle) * 0.018D;
                motionZ += Math.sin(angle) * 0.018D;
            }
        }
    }
}
