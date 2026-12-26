package me.hua.mojiraterminator.fix.mc577.mixin;

import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
MC-577
===
Mouse buttons block all inventory controls that are not default
*/
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Shadow
	protected abstract @Nullable SlotWidget getHoveredSlot();

	@Shadow
	protected abstract void slotClicked(@Nullable SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput);

	@Invoker("checkHotbarSwap")
	protected abstract boolean mojira$invokeCheckHotbarSwap(Predicate<KeyMapping> matches);

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void mojira$handleBoundInventoryMouseKeys(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> callbackInfo) {
		AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
		if (screen.isInputCaptured()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.keyInventory.matchesMouse(event)) {
			screen.onClose();
			callbackInfo.setReturnValue(true);
			return;
		}

		if (this.mojira$invokeCheckHotbarSwap(keyMapping -> keyMapping.matchesMouse(event))) {
			callbackInfo.setReturnValue(true);
			return;
		}

		if (minecraft.options.keyDrop.matchesMouse(event)) {
			SlotWidget hoveredSlotWidget = this.getHoveredSlot();
			if (hoveredSlotWidget != null && hoveredSlotWidget.slot().hasItem()) {
				this.slotClicked(
					hoveredSlotWidget,
					hoveredSlotWidget.slot().index,
					event.hasControlDown() ? 1 : 0,
					ContainerInput.THROW
				);
			}

			callbackInfo.setReturnValue(true);
		}
	}
}
