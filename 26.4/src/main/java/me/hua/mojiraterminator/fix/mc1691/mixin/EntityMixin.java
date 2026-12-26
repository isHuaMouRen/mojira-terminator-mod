package me.hua.mojiraterminator.fix.mc1691.mixin;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/*
MC-1691
===
Sprinting / falling on thin blocks uses the block below for the particles
*/
@Mixin(Entity.class)
public abstract class EntityMixin {
	@Shadow
	public Optional<BlockPos> mainSupportingBlockPos;

	@Shadow
	protected abstract BlockPos getPrimaryStepSoundBlockPos(BlockPos pos);

	@Redirect(
		method = "spawnSprintParticle",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;getOnPosLegacy()Lnet/minecraft/core/BlockPos;"
		)
	)
	private BlockPos mojira$useSupportingBlockForSprintParticles(Entity entity) {
		return this.mojira$getParticleBlockPos(entity, entity.getOnPosLegacy());
	}

	@ModifyVariable(
		method = "updateFallDistanceAndCheckFallDamage",
		at = @At("HEAD"),
		argsOnly = true
	)
	private BlockState mojira$useSupportingBlockStateForFallParticles(BlockState blockState) {
		Entity entity = (Entity) (Object) this;
		Optional<BlockPos> supportingBlockPos = this.mainSupportingBlockPos;
		if (supportingBlockPos.isEmpty()) {
			return blockState;
		}

		BlockPos particleBlockPos = this.getPrimaryStepSoundBlockPos(supportingBlockPos.get());
		return entity.level().getBlockState(particleBlockPos);
	}

	@ModifyVariable(
		method = "updateFallDistanceAndCheckFallDamage",
		at = @At("HEAD"),
		argsOnly = true
	)
	private BlockPos mojira$useSupportingBlockPosForFallParticles(BlockPos blockPos) {
		return this.mojira$getParticleBlockPos((Entity) (Object) this, blockPos);
	}

	private BlockPos mojira$getParticleBlockPos(Entity entity, BlockPos fallback) {
		Optional<BlockPos> supportingBlockPos = this.mainSupportingBlockPos;
		return supportingBlockPos.isPresent()
			? this.getPrimaryStepSoundBlockPos(supportingBlockPos.get())
			: fallback;
	}
}
