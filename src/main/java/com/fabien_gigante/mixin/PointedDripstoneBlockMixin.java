package com.fabien_gigante.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PointedDripstoneBlock.class)
public class PointedDripstoneBlockMixin {

	// Treat a wet sponge above a stalactite like mud: it is a water source
	@Redirect(method = "lambda$getFluidAboveStalactite$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	private static boolean canDryBlock_getFluid(BlockState blockState, Object block) {
		return blockState.is(Blocks.MUD) || blockState.is(Blocks.WET_SPONGE);
	}

	// Same in the transfer logic, so the drying branch runs for a wet sponge
	@Redirect(method = "maybeTransferFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"))
	private static boolean canDryBlock_maybeTransferFluid(BlockState blockState, Object block) {
		return blockState.is(Blocks.MUD) || blockState.is(Blocks.WET_SPONGE);
	}

	// Vanilla turns the source into clay; turn a wet sponge into a dry sponge instead
	@Redirect(method = "maybeTransferFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private static boolean dryBlock(ServerLevel level, BlockPos pos, BlockState state) {
		if (level.getBlockState(pos).is(Blocks.WET_SPONGE))
			state = Blocks.SPONGE.defaultBlockState();
		return level.setBlockAndUpdate(pos, state);
	}
}
