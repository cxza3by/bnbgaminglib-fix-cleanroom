package from.caxapoza.bnbgaminglibfix.mixin;

import from.caxapoza.bnbgaminglibfix.IFunctionReloadPostTracker;
import net.minecraft.advancements.FunctionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@Mixin(FunctionManager.class)
public abstract class MixinFunctionManager implements IFunctionReloadPostTracker {

    @Unique
    private static final Logger BNBGAMINGLIBFIX_LOGGER = LogManager.getLogger("BNBGamingLibFix");

    @Unique
    private static Method bnbgaminglibfix$onFunctionReloadPost;

    @Unique
    private static boolean bnbgaminglibfix$hookResolved = false;

    @Unique
    private static boolean bnbgaminglibfix$fallbackLogged = false;

    @Unique
    private boolean bnbgaminglibfix$postFired;

    @Override
    public void bnbgaminglibfix$markPostFired() {
        this.bnbgaminglibfix$postFired = true;
    }

    @Override
    public boolean bnbgaminglibfix$hasPostFired() {
        return this.bnbgaminglibfix$postFired;
    }

    @Inject(method = "reload", at = @At("HEAD"))
    private void bnbgaminglibfix$beforeReload(CallbackInfo ci) {
        this.bnbgaminglibfix$postFired = false;
    }

    @Inject(method = "reload", at = @At("RETURN"))
    private void bnbgaminglibfix$afterReload(CallbackInfo ci) {
        // BNBGamingCore's own ASM hook already posted the event during this reload() call.
        if (this.bnbgaminglibfix$postFired) {
            return;
        }

        if (!bnbgaminglibfix$hookResolved) {
            bnbgaminglibfix$hookResolved = true;
            try {
                Class<?> factoryClass = Class.forName("com.bloodnbonesgaming.bnbgamingcore.events.BNBEventFactory");
                bnbgaminglibfix$onFunctionReloadPost = factoryClass.getMethod("onFunctionReloadPost", FunctionManager.class);
            } catch (Throwable t) {
                BNBGAMINGLIBFIX_LOGGER.warn("Unable to find BNBEventFactory#onFunctionReloadPost; FunctionReloadEvent.Post will not be fired", t);
            }
        }

        Method hook = bnbgaminglibfix$onFunctionReloadPost;
        if (hook == null) {
            return;
        }

        try {
            if (!bnbgaminglibfix$fallbackLogged) {
                bnbgaminglibfix$fallbackLogged = true;
                BNBGAMINGLIBFIX_LOGGER.info("Firing FunctionReloadEvent.Post via fallback because BNBGamingCore's hook did not run");
            }
            hook.invoke(null, (FunctionManager) (Object) this);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            BNBGAMINGLIBFIX_LOGGER.error("Failed to post FunctionReloadEvent.Post", cause);
        } catch (Throwable t) {
            BNBGAMINGLIBFIX_LOGGER.error("Failed to invoke BNBEventFactory#onFunctionReloadPost", t);
        }
    }
}
