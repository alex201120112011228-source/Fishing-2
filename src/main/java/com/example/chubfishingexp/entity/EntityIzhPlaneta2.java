package com.example.chubfishingexp.entity;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityIzhPlaneta2 extends EntityBoat {
    private boolean running = true;
    private float fuel = 18.0F;

    public EntityIzhPlaneta2(World world) {
        super(world);
        setSize(1.75F, 1.35F);
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && !isBeingRidden()) {
            player.startRiding(this);
            return true;
        }
        return super.processInitialInteract(player, hand);
    }

    public boolean isRunning() {
        return running && fuel > 0.0F;
    }

    public float getFuel() {
        return fuel;
    }

    public void setFuel(float fuel) {
        this.fuel = Math.max(0.0F, Math.min(18.0F, fuel));
        this.running = this.fuel > 0.0F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        boolean moving = Math.abs(motionX) + Math.abs(motionZ) > 0.025D;
        if (!world.isRemote) {
            if (isRunning() && moving && isBeingRidden()) {
                fuel = Math.max(0.0F, fuel - 0.0025F);
                if (fuel <= 0.0F) running = false;
            }
        } else if (isRunning() && (moving || ticksExisted % 35 == 0)) {
            double backX = -Math.sin(Math.toRadians(rotationYaw));
            double backZ = Math.cos(Math.toRadians(rotationYaw));
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL,
                    posX + backX * 0.7D,
                    posY + 0.95D,
                    posZ + backZ * 0.7D,
                    backX * 0.015D,
                    0.035D,
                    backZ * 0.015D);
            if (ticksExisted % 80 == 0) {
                world.playSound(posX, posY, posZ,
                        com.example.chubfishingexp.client.sound.ChubFishingAllSoundsBundle.ActionSound.MOTO_IDLE.event,
                        net.minecraft.util.SoundCategory.NEUTRAL,
                        0.42F, 0.92F + rand.nextFloat() * 0.16F, false);
            }
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setFloat("IzhFuel", fuel);
        compound.setBoolean("IzhRunning", running);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        fuel = compound.hasKey("IzhFuel") ? compound.getFloat("IzhFuel") : 18.0F;
        running = compound.hasKey("IzhRunning") ? compound.getBoolean("IzhRunning") : fuel > 0.0F;
    }
}
