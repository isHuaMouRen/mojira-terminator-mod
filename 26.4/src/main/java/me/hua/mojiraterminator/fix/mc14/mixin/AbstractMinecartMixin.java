package me.hua.mojiraterminator.fix.mc14.mixin;

import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartMixin {
	/*
	MC-14
	===
	Minecarts that occupy the same space maintain their momentum
	===
	The Bug:
    	Minecarts that occupy the same space maintain their momentum.

	Steps to Reproduce:
		Build the setup as shown in the provided attachment below.
		Place around seven minecarts on the rail above the diamond block.
		Break the emerald block and watch the minecarts closely.
		Take note as to whether or not minecarts that occupy the same space maintain their momentum.
	Observed Behavior:
		The minecarts maintain their momentum, although they are not being pushed by anything but themselves.

	Expected Behavior:
		Minecarts that occupy the same space would not maintain their momentum.
	*/
	@Inject(method = "pushOtherMinecart", at = @At("HEAD"), cancellable = true)
	private void mojira$onlyRespondToClosingMinecartPairs(AbstractMinecart otherMinecart, double xa, double za, CallbackInfo callbackInfo) {
		AbstractMinecart minecart = (AbstractMinecart) (Object) this;
		Vec3 movement = minecart.getDeltaMovement();
		Vec3 otherMovement = otherMinecart.getDeltaMovement();
		if (!movement.isFinite() || !otherMovement.isFinite()) {
			callbackInfo.cancel();
			return;
		}

		double deltaX = otherMinecart.getX() - minecart.getX();
		double deltaZ = otherMinecart.getZ() - minecart.getZ();
		if (!Double.isFinite(deltaX) || !Double.isFinite(deltaZ)) {
			callbackInfo.cancel();
			return;
		}

		double distance = Math.hypot(deltaX, deltaZ);
		if (!Double.isFinite(distance)) {
			callbackInfo.cancel();
			return;
		}

		double normalX;
		double normalZ;
		if (distance > 1.0E-7) {
			normalX = deltaX / distance;
			normalZ = deltaZ / distance;
		} else {
			double relativeX = movement.x - otherMovement.x;
			double relativeZ = movement.z - otherMovement.z;
			double relativeSpeed = Math.hypot(relativeX, relativeZ);
			if (!Double.isFinite(relativeSpeed)) {
				callbackInfo.cancel();
				return;
			}

			if (relativeSpeed > 1.0E-7) {
				normalX = -relativeX / relativeSpeed;
				normalZ = -relativeZ / relativeSpeed;
			} else {
				normalX = minecart.getId() < otherMinecart.getId() ? 1.0 : -1.0;
				normalZ = 0.0;
			}
		}

		double relativeNormalSpeed = (movement.x - otherMovement.x) * normalX + (movement.z - otherMovement.z) * normalZ;
		if (!Double.isFinite(relativeNormalSpeed) || relativeNormalSpeed <= 0.0) {
			callbackInfo.cancel();
		}
	}
}
