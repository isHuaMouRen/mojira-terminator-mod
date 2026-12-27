package me.hua.mojiraterminator.fix.mc6637.mixin;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
MC-6637
===
Swapping bottles after brewing does not award Local Brewery advancement
*/
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
	@Unique
	private ItemStack mojira$potionBeforeClick = ItemStack.EMPTY;

	@Inject(method = "doClick", at = @At("HEAD"))
	private void mojira$savePotionBeforeClick(
		int slotId,
		int button,
		ContainerInput containerInput,
		Player player,
		CallbackInfo callbackInfo
	) {
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		this.mojira$potionBeforeClick = ItemStack.EMPTY;

		if (!(menu instanceof BrewingStandMenu) || slotId < 0 || slotId >= menu.slots.size()) {
			return;
		}

		Slot slot = menu.slots.get(slotId);
		if (slot.container instanceof BrewingStandBlockEntity
			&& slot.getContainerSlot() >= 0
			&& slot.getContainerSlot() <= 2) {
			this.mojira$potionBeforeClick = slot.getItem().copy();
		}
	}

	@Inject(method = "doClick", at = @At("TAIL"))
	private void mojira$triggerBrewedPotionOnPotionSwap(
		int slotId,
		int button,
		ContainerInput containerInput,
		Player player,
		CallbackInfo callbackInfo
	) {
		PotionContents potionContents = this.mojira$potionBeforeClick.get(
			DataComponents.POTION_CONTENTS
		);
		this.mojira$potionBeforeClick = ItemStack.EMPTY;

		if (potionContents != null
			&& potionContents.potion().isPresent()
			&& player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.BREWED_POTION.trigger(serverPlayer, potionContents);
		}
	}
}
