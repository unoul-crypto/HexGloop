package com.samsthenerd.hexgloop.blocks;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociAtHome;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IRedirectLocus;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.server.world.ServerWorld;

public class BlockSyncetrix extends GloopCircleComponent implements ILociAtHome, IRedirectLocus{

    public static DirectionProperty FACING = Properties.FACING;
    public static final int SYNC_RANGE = 16;
    
    public BlockSyncetrix(Settings settings) {
        super(settings);
        this.setDefaultState(
            this.stateManager.getDefaultState()
                .with(ENERGIZED, false)
                .with(FACING, Direction.NORTH)
        );
    }

    @Override
    @Nullable
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return (BlockState)this.getDefaultState().with(FACING, ctx.getPlayerLookDirection());
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> pBuilder) {
        super.appendProperties(pBuilder);
        pBuilder.add(FACING);
    }


    public boolean canEnterFromDirection(Direction enterDir, BlockPos pos, BlockState bs, ServerWorld world){
        return true;
    }

    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState bs, World world){
        return EnumSet.of(bs.get(FACING));
    }

    public BlockPos forceNextPos(BlockPos currentPos, BlockState currentState, World world, 
        List<BlockPos> trackedBlocks, Set<BlockPos> knownBlocks){
        BlockPos immediatePos = currentPos.offset(currentState.get(FACING));
        BlockState immediateState = world.getBlockState(immediatePos);
        if (world instanceof ServerWorld server && immediateState.getBlock() instanceof
                at.petrak.hexcasting.api.casting.circles.ICircleComponent component
                && component.canEnterFromDirection(currentState.get(FACING), immediatePos, immediateState, server)) {
            return immediatePos;
        }
        // find another syncetrix
        for(int i = 1; i <= SYNC_RANGE; i++){
            BlockPos checkPos = currentPos.offset(currentState.get(FACING), i);
            BlockState checkState = world.getBlockState(checkPos);
            if(checkState.getBlock() instanceof BlockSyncetrix){
                return checkPos;
            }
        }
        return null; 
    }

    // it's not really a directional block
    public Direction normalDir(BlockPos pos, BlockState bs, World world, int recursionLeft){
        return bs.get(FACING);
    }

    public HexPattern getPattern(BlockPos pos, BlockState bs, World world){
        return null;
    }

    public float particleHeight(BlockPos pos, BlockState bs, World world){
        return 0.75f;
    }


}
