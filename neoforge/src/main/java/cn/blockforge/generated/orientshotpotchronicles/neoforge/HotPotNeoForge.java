// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import net.minecraft.world.item.crafting.Ingredient;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.common.util.TriState;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.level.BlockEvent;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge 保留注册表解冻窗口及原生资源重载事件。 */
@Mod("orients_hotpot_chronicles")
public final class HotPotNeoForge {
    private static boolean contentRegistered;
    public HotPotNeoForge(IEventBus modBus, ModContainer container) {
        // mryt233 改：独立前置由 FML 装在自己的总线上，火锅不替其安装。
        // mryt233 改：非原生原料由原配方谓词逐项兜底。
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent event) -> HotPotRecipes.tagsChanged());
        HotPotRecipes.installNativeIngredientCheck(ingredient -> ((Ingredient) ingredient).getCustomIngredient() == null);
        // mryt233 改：重定向的顶面先检查点击许可；ItemStack.useOn 仍触发加载器放置事件及取消回滚。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock.installStackUseGate((context, original) -> {
            // 原版方块交互先于物品交互；重定向不能借方块回调绕过原点击的 useItem 禁令。
            if (!allowsStackUse(context, original)) return false;
            if (original.getBlockPos().equals(context.getClickedPos()) && original.getDirection() == context.getClickedFace()) return true;
            return allowsStackUse(context, new net.minecraft.world.phys.BlockHitResult(context.getClickLocation(),
                context.getClickedFace(), context.getClickedPos(), context.isInside()));
        });
        // 第一次 RegisterEvent 在解冻之后，物品与方块构造需要这个原生窗口。
        modBus.addListener((RegisterEvent event) -> {
            if (contentRegistered) return;
            contentRegistered = true;
            HotpotContentModule.HOST.registerAll();
            HotpotContentModule.HOST.runtime(callback -> NeoForge.EVENT_BUS.addListener(
                (ServerStartedEvent e) -> callback.run()));
            NeoForgePlatform.afterContentRegistration();
        });
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS)) {
                // mryt233 改：9 种野生作物使用公共生态规则，橙树仍走原版添加类型。
                event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, WildCropBiomeModifier.ID,
                    () -> WildCropBiomeModifier.CODEC);
            }
        });
        // 开发命令依赖原生事件参数，正式包不携带实现。
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> HotpotContentModule.development(
            "NeoForgeDevTests", "register", new Class<?>[]{RegisterCommandsEvent.class}, event));
        if (Boolean.getBoolean("hotpot.expreg")) HotpotContentModule.development("NeoForgeRegProbe", "register", new Class<?>[]{IEventBus.class}, modBus);
        if (Boolean.getBoolean("hotpot.opt3c")) HotpotContentModule.development("Opt3cNeoForgeProbe", "install", new Class<?>[]{IEventBus.class}, modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {
            if (!event.isCanceled() && event.getState().getBlock() instanceof CuttingBoardBlock
                && event.getLevel() instanceof ServerLevel level
                && HotPotBreaking.redirect(level, event.getPlayer(), event.getPos(), event.getState(), level.getBlockEntity(event.getPos()))) {
                event.setCanceled(true);
            }
        });
        // mryt233 改：潜行接管同样尊重方块和物品的使用许可。
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.RightClickBlock event) -> {
            var result = protectedUse(event.isCanceled(), event.getUseBlock(), event.getUseItem(), () -> {
                var knife = CuttingBoardBlock.onSneakKnifeUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                if (knife != InteractionResult.PASS) return knife;
                var rack = PrepRackBlock.onSneakUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                return rack != InteractionResult.PASS ? rack
                    : KaleidoscopeTavernCompat.onUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
            });
            if (result != InteractionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        });
        // 两端原生资源重载 API 不同，统一通知公共宿主。
    }
    private static boolean allowsStackUse(net.minecraft.world.item.context.UseOnContext ctx, net.minecraft.world.phys.BlockHitResult hit) {
        var event = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(ctx.getPlayer(), ctx.getHand(), hit.getBlockPos(), hit);
        return !event.isCanceled() && !event.getUseItem().isFalse() && !event.getUseBlock().isFalse();
    }

    static InteractionResult protectedUse(boolean canceled, TriState block, TriState item,
                                          java.util.function.Supplier<InteractionResult> use) {
        return canceled || block == TriState.FALSE || item == TriState.FALSE ? InteractionResult.PASS : use.get();
    }

    static void clientHooks(ClientHooks hooks) { HotpotContentModule.HOST.client(hooks); }
}
