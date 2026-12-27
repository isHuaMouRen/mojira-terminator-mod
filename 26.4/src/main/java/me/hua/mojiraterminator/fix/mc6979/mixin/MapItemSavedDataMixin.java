package me.hua.mojiraterminator.fix.mc6979.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
MC-6979
===
The white markers on maps created in the nether or end dimensions don't disappear when viewing the maps in the overworld until the world is reloaded
*/
@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
	@Shadow
	public ResourceKey<Level> dimension;

	@Invoker("removeDecoration")
	abstract void mojira$invokeRemoveDecoration(String identifier);

	@Inject(method = "tickCarriedBy", at = @At("HEAD"))
	private void mojira$removePlayerMarkerWhenDimensionChanges(
		Player player,
		ItemStack itemStack,
		@Nullable ItemFrame itemFrame,
		CallbackInfo callbackInfo
	) {
		if (itemFrame != null
			|| player.level().dimension().equals(this.dimension)) {
			return;
		}

		this.mojira$invokeRemoveDecoration(player.getPlainTextName());
	}
}
