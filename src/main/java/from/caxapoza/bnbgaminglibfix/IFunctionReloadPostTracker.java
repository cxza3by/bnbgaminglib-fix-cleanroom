package from.caxapoza.bnbgaminglibfix;

/**
 * Duck interface added to {@link net.minecraft.advancements.FunctionManager} by our mixin
 * so it can record when BNBGamingCore's hook (or anything else) already fires
 * {@code FunctionReloadEvent.Post} during the current {@code reload()} call.
 */
public interface IFunctionReloadPostTracker {
    void bnbgaminglibfix$markPostFired();

    boolean bnbgaminglibfix$hasPostFired();
}
