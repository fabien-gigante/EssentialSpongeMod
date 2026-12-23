package com.fabien_gigante.mixin;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock.FluidInfo;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(PointedDripstoneBlock.class)
public class PointedDripstoneBlockMixin {

	@Redirect(method = "method_33279", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
	private static boolean canDryBlock_getFluid(BlockState blockState, Block block) {
		return blockState.is(Blocks.MUD) || blockState.is(Blocks.WET_SPONGE);
	}
	@Redirect(method = "maybeTransferFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
	private static boolean canDryBlock_dripTick(BlockState blockState, Block block) {
		return blockState.is(Blocks.MUD) || blockState.is(Blocks.WET_SPONGE);
	}

	@Redirect(method = "maybeTransferFluid",at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private static boolean dryBlock_preventDefault(ServerLevel world, BlockPos pos, BlockState state) { return false; }

	@Inject(method = "maybeTransferFluid",at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", shift = Shift.AFTER), locals = LocalCapture.CAPTURE_FAILHARD)
	private static void dryBlock(BlockState state, ServerLevel world, BlockPos pos, float dripChance, CallbackInfo ci , Optional<FluidInfo> optional) {
		BlockState sourceState = optional.get().sourceState(); BlockPos sourcePos = optional.get().pos();
		Block targetBlock = sourceState.is(Blocks.WET_SPONGE) ? Blocks.SPONGE : Blocks.CLAY;
		world.setBlockAndUpdate(sourcePos, targetBlock.defaultBlockState());
	}
}
