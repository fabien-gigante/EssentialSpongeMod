package com.fabien_gigante.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IronGolem.class)
public abstract class IronGolemEntityMixin extends Entity {
	public IronGolemEntityMixin(EntityType<?> type, Level world) { super(type, world); }

	// Iron golems drop a tear when given a poppy
	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
	private void interactMobWithFlower(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack itemStack = player.getItemInHand(hand);
		if (itemStack.is(Items.POPPY)) {
			Level world = this.level();
			if (!player.getAbilities().instabuild)
				itemStack.shrink(1);
			if (!world.isClientSide() && this.random.nextFloat() < 0.125f) {
				this.playSound(SoundEvents.IRON_GOLEM_ATTACK, .5F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 2.0F);
				if (world instanceof ServerLevel serverLevel)
					this.spawnAtLocation(serverLevel, Items.IRON_NUGGET);
				this.gameEvent(GameEvent.ENTITY_PLACE);
			}
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}
}
