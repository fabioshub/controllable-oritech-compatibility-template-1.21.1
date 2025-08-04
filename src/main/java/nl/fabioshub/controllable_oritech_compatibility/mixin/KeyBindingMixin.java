package nl.fabioshub.controllable_oritech_compatibility.mixin;

import nl.fabioshub.controllable_oritech_compatibility.util.KeyCompatUtil;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyBinding.class)
public class KeyBindingMixin {
    
    @Inject(method = "isPressed", at = @At("RETURN"), cancellable = true)
    private void injectControllerSupport(CallbackInfoReturnable<Boolean> cir) {
        // Only inject controller support if the keyboard/mouse didn't detect input
        if (!cir.getReturnValue()) {
            KeyBinding self = (KeyBinding) (Object) this;
            if (KeyCompatUtil.isControllerButtonPressed(self)) {
                cir.setReturnValue(true);
            }
        }
    }
}