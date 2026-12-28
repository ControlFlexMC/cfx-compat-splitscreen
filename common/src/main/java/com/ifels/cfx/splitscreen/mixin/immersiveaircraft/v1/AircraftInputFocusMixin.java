package com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1;

import com.ifels.cfx.splitscreen.FocusCompat;
import com.ifels.cfx.splitscreen.Patch;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Immersive Aircraft flight inputs.
 *
 * <p>{@code AircraftInput.strength(KeyMapping)} and {@code throttle()} bail out with
 * {@code client.screen != null || !client.isWindowActive()} before reading any key state, so no
 * input channel (ControlFlex key mapping, event bus, or a physical key) can reach the aircraft
 * while the window is unfocused. Only that {@code isWindowActive()} call is relaxed, and only
 * while "Pause on lost focus" is off.</p>
 *
 * <p>{@code @Pseudo} plus {@code require = 0} keep the patch fail-soft: a missing target mod or a
 * changed method signature disables the injection instead of crashing the game.</p>
 */
@Pseudo
@Mixin(targets = "immersive_aircraft.client.AircraftInput")
public abstract class AircraftInputFocusMixin {

    @Redirect(
            method = {"strength", "throttle"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z"),
            require = 0)
    private static boolean cfx$unfocusedInput(Minecraft client) {
        return FocusCompat.inputActiveFor(Patch.IMMERSIVE_AIRCRAFT, client.isWindowActive());
    }
}
