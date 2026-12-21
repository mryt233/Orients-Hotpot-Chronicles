// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.forge;

import cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.phys.BlockHitResult;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropConfigFilter;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.minecraft.core.registries.Registries;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraft.server.level.ServerLevel;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

/** Forge 保留注册表解冻窗口及原生资源重载事件。 */
@Mod(HotPot.MOD_ID)
public final class HotPotForge {
    private static boolean contentRegistered;

    public HotPotForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        // mryt233 改：独立监听具体登记阶段，不走只执行一次的内容初始化分支。
        modBus.addListener((RegisterEvent event) -> event.register(Registries.PLACEMENT_MODIFIER_TYPE,
            WildCropConfigFilter.ID, () -> WildCropConfigFilter.TYPE));
        modBus.addListener((RegisterEvent event) -> {
            // mryt233 改：Forge 47 的音效表先于方块内容窗口关闭，必须在本表原生事件注册。
            if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
                cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotSounds.register(
                    (id, sound) -> event.register(Registries.SOUND_EVENT, id, () -> sound));
            }
            event.register(Registries.LOOT_POOL_ENTRY_TYPE, FilefishFishing.ID, () -> FilefishFishing.TYPE);
            event.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, WildCropBiomeModifier.ID, () -> WildCropBiomeModifier.CODEC);
        });
        HotPotRecipes.installIngredientClassifier(Ingredient::isVanilla);
        MinecraftForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
            if (event.getType() == VillagerProfession.FISHERMAN) {
                event.getTrades().get(FilefishTrades.EXPERT_LEVEL).add(FilefishTrades.EXPERT);
                event.getTrades().get(FilefishTrades.MASTER_LEVEL).add(FilefishTrades.MASTER);
            }
        });
        BenchBlock.installStackUseGate((context, original) -> {
            if (original.getBlockPos().equals(context.getClickedPos()) && original.getDirection() == context.getClickedFace()) return true;
            var redirected = new PlayerInteractEvent.RightClickBlock(context.getPlayer(), context.getHand(), context.getClickedPos(),
                new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()));
            return !MinecraftForge.EVENT_BUS.post(redirected) && redirected.getUseBlock() != Event.Result.DENY
                && redirected.getUseItem() != Event.Result.DENY;
        });
        // 第一次 RegisterEvent 在解冻之后，物品与方块构造需要这个原生窗口；
        // Forge 1.20.1 的模组构造并发执行，延迟到此处再校验/回退安装前置，避免与 orient_framework 构造竞态。
        modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> {
            if (contentRegistered) {
                return;
            }
            contentRegistered = true;
            ForgePlatform.install(modBus);
            HotpotContentModule.HOST.registerAll();
            HotpotContentModule.HOST.runtime(callback ->
                MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> callback.run()));
            ForgePlatform.afterContentRegistration();
        });
        if (FMLEnvironment.dist.isClient()) {
            new ForgeClient(modBus);
        }
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {
            if (!event.isCanceled() && event.getState().getBlock() instanceof CuttingBoardBlock
                && event.getLevel() instanceof ServerLevel level
                && HotPotBreaking.redirect(level, event.getPlayer(), event.getPos(), event.getState(), level.getBlockEntity(event.getPos()))) {
                event.setCanceled(true);
            }
        });
        // mryt233 改：两种拒绝都须在架体换材、插刀或取饮的副作用之前判定。
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.RightClickBlock event) -> {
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
        // 开发命令依赖原生事件参数，正式包不携带实现。
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> HotpotContentModule.development(
            "ForgeDevTests", "register", new Class<?>[]{RegisterCommandsEvent.class}, event));
        if (Boolean.getBoolean("hotpot.expreg")) {
            HotpotContentModule.development("ForgeRegProbe", "register", new Class<?>[]{IEventBus.class}, modBus);
        }
        // mryt233 改：仅在标签可用时换索引，曲谱等成功提交后由公共回调同步。
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TagsUpdatedEvent event) ->
            HotPotRecipes.invalidateCookingIndex());
    }

    static InteractionResult protectedUse(boolean canceled, Event.Result block, Event.Result item,
                                          java.util.function.Supplier<InteractionResult> use) {
        return canceled || block == Event.Result.DENY || item == Event.Result.DENY ? InteractionResult.PASS : use.get();
    }

    static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }
}
