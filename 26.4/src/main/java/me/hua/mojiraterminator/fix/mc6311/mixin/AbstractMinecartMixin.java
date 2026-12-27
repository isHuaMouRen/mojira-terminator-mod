package me.hua.mojiraterminator.fix.mc6311.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
MC-6311
===
Minecarts don't bounce off redstone blocks when on powered rail
*/
@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {
	@Unique
	private Vec3 mojira$movementBeforeTrackMove = Vec3.ZERO;

	@Inject(method = "getRedstoneDirection", at = @At("HEAD"), cancellable = true)
	private void mojira$useFullBlockWallDirection(
		BlockPos railPos,
		CallbackInfoReturnable<Vec3> callbackInfo
	) {
		AbstractMinecart minecart = (AbstractMinecart) (Object) this;
		BlockState railState = minecart.level().getBlockState(railPos);
		if (!railState.is(Blocks.POWERED_RAIL)
			|| !railState.getValue(PoweredRailBlock.POWERED)) {
			callbackInfo.setReturnValue(Vec3.ZERO);
			return;
		}

		RailShape shape = railState.getValue(
			((BaseRailBlock) railState.getBlock()).getShapeProperty()
		);
		if (shape == RailShape.EAST_WEST) {
			if (this.mojira$isFullCollisionBlock(railPos.west())) {
				callbackInfo.setReturnValue(new Vec3(1.0, 0.0, 0.0));
			} else if (this.mojira$isFullCollisionBlock(railPos.east())) {
				callbackInfo.setReturnValue(new Vec3(-1.0, 0.0, 0.0));
			} else {
				callbackInfo.setReturnValue(Vec3.ZERO);
			}
		} else if (shape == RailShape.NORTH_SOUTH) {
			if (this.mojira$isFullCollisionBlock(railPos.north())) {
				callbackInfo.setReturnValue(new Vec3(0.0, 0.0, 1.0));
			} else if (this.mojira$isFullCollisionBlock(railPos.south())) {
				callbackInfo.setReturnValue(new Vec3(0.0, 0.0, -1.0));
			} else {
				callbackInfo.setReturnValue(Vec3.ZERO);
			}
		} else {
			callbackInfo.setReturnValue(Vec3.ZERO);
		}
	}

	@Inject(method = "move", at = @At("HEAD"))
	private void mojira$saveMovementBeforeCollision(
		MoverType moverType,
		Vec3 movement,
		CallbackInfo callbackInfo
	) {
		AbstractMinecart minecart = (AbstractMinecart) (Object) this;
		this.mojira$movementBeforeTrackMove = movement.horizontalDistanceSqr() > 1.0E-12
			? movement
			: minecart.getDeltaMovement();
	}

	@Inject(method = "move", at = @At("TAIL"))
	private void mojira$bounceOffFullBlockWall(
		MoverType moverType,
		Vec3 movementBeforeCollision,
		CallbackInfo callbackInfo
	) {
		AbstractMinecart minecart = (AbstractMinecart) (Object) this;
		BlockPos railPos = minecart.getCurrentBlockPosOrRailBelow();
		BlockState railState = minecart.level().getBlockState(railPos);
		if (!railState.is(Blocks.POWERED_RAIL)
			|| !railState.getValue(PoweredRailBlock.POWERED)) {
			return;
		}

		RailShape shape = railState.getValue(PoweredRailBlock.SHAPE);
		Vec3 movement = this.mojira$movementBeforeTrackMove;
		if (movement.horizontalDistanceSqr() <= 1.0E-12) {
			movement = movementBeforeCollision;
		}
		Vec3 reversed = null;
		if (shape == RailShape.EAST_WEST) {
			if (movement.x < -1.0E-6
				&& this.mojira$isFullCollisionBlock(railPos.west())) {
				reversed = new Vec3(-movement.x, movement.y, movement.z);
			} else if (movement.x > 1.0E-6
				&& this.mojira$isFullCollisionBlock(railPos.east())) {
				reversed = new Vec3(-movement.x, movement.y, movement.z);
			}
		} else if (shape == RailShape.NORTH_SOUTH) {
			if (movement.z < -1.0E-6
				&& this.mojira$isFullCollisionBlock(railPos.north())) {
				reversed = new Vec3(movement.x, movement.y, -movement.z);
			} else if (movement.z > 1.0E-6
				&& this.mojira$isFullCollisionBlock(railPos.south())) {
				reversed = new Vec3(movement.x, movement.y, -movement.z);
			}
		}

		if (reversed != null) {
			minecart.setDeltaMovement(reversed);
		}
	}

	private boolean mojira$isFullCollisionBlock(BlockPos pos) {
		AbstractMinecart minecart = (AbstractMinecart) (Object) this;
		BlockState state = minecart.level().getBlockState(pos);
		return state.is(Blocks.REDSTONE_BLOCK)
			|| state.isCollisionShapeFullBlock(minecart.level(), pos);
	}
}
