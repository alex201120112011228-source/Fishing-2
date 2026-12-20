package com.example.chubfishingexp.block;

import com.example.chubfishingexp.entity.EntityFishingSeat;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockFishingChair extends Block {
    private static final AxisAlignedBB SHAPE =
            new AxisAlignedBB(0.12D, 0.0D, 0.12D, 0.88D, 0.95D, 0.88D);

    public BlockFishingChair() {
        super(Material.WOOD);
        setHardness(1.0F);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
                                    EntityPlayer player, EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        if (!world.isRemote && !player.isRiding()) {
            EntityFishingSeat seat = new EntityFishingSeat(world);
            seat.setPosition(pos.getX() + 0.5D, pos.getY() + 0.58D, pos.getZ() + 0.5D);
            world.spawnEntity(seat);
            player.startRiding(seat);
        }
        return true;
    }
}
