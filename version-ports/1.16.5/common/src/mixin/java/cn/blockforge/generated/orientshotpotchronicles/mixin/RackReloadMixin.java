// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 两加载器共用原版的成功提交屏障，异常完成时不触碰旧规则。 */
@Mixin(MinecraftServer.class)
public abstract class RackReloadMixin {
    @Inject(method="reloadResources",at=@At("RETURN"),cancellable=true)
    private void hotpot$reloadRackRules(Collection<String> packs, CallbackInfoReturnable<CompletableFuture<Void>> ci) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        // mryt233 改：返回的 future 包含规则提交与广播，调用者不会在同步前收到完成回执。
        // mryt233 改：只有当前服已采纳资源且全链成功后才提交、广播，失败不触碰旧曲谱。
        ci.setReturnValue(RackRules.afterDataReload(ci.getReturnValue(), server, () -> {
            HotPotRecipes.invalidateCookingIndex();
            RackRules.reload(server);
            cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRuntime.afterReload(server);
        }));
    }
}
