package from.caxapoza.bnbgaminglibfix.mixin;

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
public abstract class MixinFunctionManager {

    @Unique
    private static final Logger BNBGAMINGLIBFIX_LOGGER = LogManager.getLogger("BNBGamingLibFix");

    @Unique
    private static Method bnbgaminglibfix$onFunctionReloadPost;

    @Unique
    private static boolean bnbgaminglibfix$checked = false;

    @Unique
    private long bnbgaminglibfix$lastPostTime;

    @Inject(method = "reload", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/FunctionManager;loadFunctions()V"))
    private void bnbgaminglibfix$triggerFunctionReloadPost(CallbackInfo ci) {
        if (!bnbgaminglibfix$checked) {
            bnbgaminglibfix$checked = true;
            try {
                Class<?> factoryClass = Class.forName("com.bloodnbonesgaming.bnbgamingcore.events.BNBEventFactory");
                bnbgaminglibfix$onFunctionReloadPost = factoryClass.getMethod("onFunctionReloadPost", FunctionManager.class);
            } catch (Throwable t) {
                BNBGAMINGLIBFIX_LOGGER.warn("Unable to find BNBEventFactory#onFunctionReloadPost; FunctionReloadEvent.Post will not be fired", t);
            }
        }

        Method hook = bnbgaminglibfix$onFunctionReloadPost;
        if (hook != null) {
            // Guard against firing twice when BNBGamingCore's own ASM hook also applied (e.g. non-Cleanroom runtimes).
            long now = System.nanoTime();
            if (now - this.bnbgaminglibfix$lastPostTime < 50_000_000L) {
                return;
            }
            this.bnbgaminglibfix$lastPostTime = now;

            try {
                hook.invoke(null, (FunctionManager) (Object) this);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                BNBGAMINGLIBFIX_LOGGER.error("Failed to post FunctionReloadEvent.Post", cause);
            } catch (Throwable t) {
                BNBGAMINGLIBFIX_LOGGER.error("Failed to invoke BNBEventFactory#onFunctionReloadPost", t);
            }
        }
    }
}
