package com.example.chubfishingexp.entity;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class EntityIzhPlaneta2 extends EntityBoat {
    private boolean running = true;
    private float fuel = 18.0F;

    public EntityIzhPlaneta2(World world) {
        super(world);
        setSize(1.5F, 1.25F);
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
