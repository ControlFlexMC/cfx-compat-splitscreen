package com.ifels.cfx.splitscreen.mixin.immersiveaircraft.v1;

import com.ifels.cfx.splitscreen.FocusCompat;
import com.ifels.cfx.splitscreen.Patch;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Immersive Aircraft mouse-control flight inputs.
 *
 * <p>{@code MouseFlight.tick()}, {@code yawInput()} and {@code pitchInput()} gate their input on
 * {@code Minecraft.isWindowActive()} as well. Relaxing those three calls keeps the mouse-control
 * mode consistent with {@link AircraftInputFocusMixin} while the window is unfocused.</p>
 */
@Pseudo
@Mixin(targets = "immersive_aircraft.client.MouseFlight")
public abstract class MouseFlightFocusMixin {

    @Redirect(
            method = {"tick", "yawInput", "pitchInput"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z"),
            require = 0)
    private static boolean cfx$unfocusedInput(Minecraft client) {
        return FocusCompat.inputActiveFor(Patch.IMMERSIVE_AIRCRAFT, client.isWindowActive());
    }
}
