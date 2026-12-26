package me.hua.mojiraterminator.fix.mc4490.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
MC-4490
===
Fishing line not attached to fishing rod in third person while crouching
===
The bug
    The rod is not attached to the pole when you crouch in 3rd person.

How to reproduce
	Cast your fishing rod

	Go 3rd person

	Crouch and look at the rod
*/
@Mixin(FishingHookRenderer.class)
public abstract class FishingHookRendererMixin {
	@Inject(method = "getPlayerHandPos", at = @At("HEAD"), cancellable = true)
	private void mojira$useCorrectCrouchingHandPosition(
		Player player,
		float swingAmount,
		float partialTick,
		CallbackInfoReturnable<Vec3> callbackInfo
	) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.getCameraType().isFirstPerson()) {
			return;
		}
		if (!player.isCrouching()) {
			return;
		}

		HumanoidArm holdingArm = FishingHookRenderer.getHoldingArm(player);
		int handDirection = holdingArm == HumanoidArm.RIGHT ? 1 : -1;
		float bodyRotation = (float) (Math.toRadians(
			(float) net.minecraft.util.Mth.lerp(
				partialTick,
				player.yBodyRotO,
				player.yBodyRot
			)
		));

		double sin = Math.sin(bodyRotation);
		double cos = Math.cos(bodyRotation);
		double scale = player.getScale();
		double sideOffset = handDirection * 0.35 * scale;
		double forwardOffset = 0.8 * scale;
		double verticalOffset = 0.45 * scale;
		double crouchingOffset = 0.3 * scale;

		Vec3 handPosition = player.getEyePosition(partialTick).add(
			-cos * sideOffset - sin * forwardOffset,
			-crouchingOffset - verticalOffset,
			-sin * sideOffset + cos * forwardOffset
		);
		callbackInfo.setReturnValue(handPosition);
	}
}
