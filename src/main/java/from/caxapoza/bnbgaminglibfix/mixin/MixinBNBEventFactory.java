package from.caxapoza.bnbgaminglibfix.mixin;

import from.caxapoza.bnbgaminglibfix.IFunctionReloadPostTracker;
import net.minecraft.advancements.FunctionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.bloodnbonesgaming.bnbgamingcore.events.BNBEventFactory")
public abstract class MixinBNBEventFactory {

    @Inject(method = "onFunctionReloadPost", at = @At("HEAD"), remap = false)
    private static void bnbgaminglibfix$trackPostCall(FunctionManager manager, CallbackInfo ci) {
        if (manager instanceof IFunctionReloadPostTracker) {
            ((IFunctionReloadPostTracker) manager).bnbgaminglibfix$markPostFired();
        }
    }
}
