// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

import cn.blockforge.orient.framework.client.BakedQuadRemap;
import cn.blockforge.orient.framework.client.ClientContent;
import cn.blockforge.orient.framework.client.ClientItemRenderers;
import cn.blockforge.orient.framework.client.SwappableModelRule;
import cn.blockforge.orient.framework.game.MaterialRenderHost;
import cn.blockforge.orient.framework.pure.DeferredRegistrations;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import cn.blockforge.orient.framework.client.ClientContent.BlockRendererFactory;
import cn.blockforge.orient.framework.client.ClientContent.EntityRendererFactory;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.client.model.data.EmptyModelData;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.DrawHighlightEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/** 各登记器通过原生事件落地；也支持 client(hooks) 晚于事件的初始化顺序。 */
final class ForgeClientContent implements ClientContent {
    private final DeferredRegistrations<FMLClientSetupEvent> setup = new DeferredRegistrations<>();
    private final List<SwappableModelRule> modelRules = new CopyOnWriteArrayList<>();

    static void install(IEventBus bus) {
        ForgeClientContent content = new ForgeClientContent();
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> content.setup.bind(e)));
        bus.addListener((ModelBakeEvent e) -> content.onModifyBakingResult(e));
        ClientContent.install(content);
        ClientItemRenderers.install(ForgeClientExtensions::register);
    }

    @Override
    public <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void menu(MenuType<M> type, ScreenFactory<M, S> factory) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(factory);
        setup.add(e -> MenuScreens.register(type, factory::create));
    }

    @Override
    public <T extends BlockEntity> void blockEntityRenderer(BlockEntityType<T> type, BlockRendererFactory<T> factory) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(factory);
        setup.add(e -> ClientRegistry.bindTileEntityRenderer(type, factory::create));
    }

    @Override
    public <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererFactory<T> factory) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(factory);
        setup.add(e -> RenderingRegistry.registerEntityRenderingHandler(type, factory::create));
    }

    @Override
    public void tooltip(Tooltip callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((ItemTooltipEvent e) ->
            callback.append(e.getItemStack(), e.getPlayer(), e.getFlags(), e.getToolTip()));
    }

    @Override
    public void armorModels(ArmorModel factory, Item... items) {
        Objects.requireNonNull(factory);
        if (items.length == 0) throw new IllegalArgumentException("no armor items");
        Item[] copy = items.clone();
        for (Item item : copy) {
            if (!(item instanceof ArmorItem)) throw new IllegalArgumentException("armor item required: " + item);
        }
        cn.blockforge.orient.framework.client.LegacyArmorRenderers.register(factory,copy);
    }

    @Override
    public void onDisconnect(Runnable callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggedOutEvent e) -> {
            if (e.getPlayer() != null) callback.run();
        });
    }

    @Override
    @SuppressWarnings("removal")
    public void cutout(Block... blocks) {
        Block[] copy = blocks.clone();
        setup.add(e -> {
            for (net.minecraft.world.level.block.Block block : copy) {
                ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
            }
        });
    }

    @Override
    public void screens(ScreenInit initializer) {
        Objects.requireNonNull(initializer);
        Map<Screen, ScreenHooks> hooks = new java.util.WeakHashMap<>();
        MinecraftForge.EVENT_BUS.addListener((GuiScreenEvent.InitGuiEvent.Post e) -> {
            ScreenHooks value = initializer.init(e.getGui(), e::addWidget);
            if (value == null) hooks.remove(e.getGui()); else hooks.put(e.getGui(), value);
        });
        MinecraftForge.EVENT_BUS.addListener((GuiScreenEvent.DrawScreenEvent.Pre e) -> {
            ScreenHooks value = hooks.get(e.getGui());
            if (value != null) value.beforeRender().run();
        });
        MinecraftForge.EVENT_BUS.addListener((GuiScreenEvent.MouseScrollEvent.Pre e) -> {
            ScreenHooks value = hooks.get(e.getGui());
            if (value != null && !value.scroll().allow(e.getMouseX(), e.getMouseY(), e.getScrollDelta())) e.setCanceled(true);
        });
    }

    @Override
    public void blockOutline(BlockOutline callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((DrawHighlightEvent.HighlightBlock e) -> {
            net.minecraft.client.Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;
            net.minecraft.core.BlockPos pos = e.getTarget().getBlockPos();
            net.minecraft.world.phys.Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
            if (callback.render(mc.level.getBlockState(pos), pos, camera.x, camera.y, camera.z,
                    e.getMatrix(), e.getBuffers().getBuffer(RenderType.lines()))) {
                e.setCanceled(true);
            }
        });
    }

    @Override
    public void wrappedModels(SwappableModelRule rule) {
        modelRules.add(Objects.requireNonNull(rule));
    }

    @Override
    public void refreshBlockModel(Level level, BlockPos pos) {
        if (level != null && level.isClientSide && pos != null) {
            net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                be.requestModelDataUpdate();
            }
            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, 8 | cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
            Minecraft.getInstance().levelRenderer.setBlocksDirty(
                pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }
    }

    @Override
    public void clientTick(Runnable callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                callback.run();
            }
        });
    }

    @Override
    public void hudRender(HudRender callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((RenderGameOverlayEvent.Post e) -> {
            if (e.getType() == RenderGameOverlayEvent.ElementType.ALL) {
                callback.render(new cn.blockforge.orient.framework.client.LegacyGui(e.getMatrixStack()), e.getPartialTicks());
            }
        });
    }

    @Override
    public void keyMappings(KeyMapping... mappings) {
        Objects.requireNonNull(mappings);
        KeyMapping[] copy = mappings.clone();
        setup.add(e -> {
            for (KeyMapping mapping : copy) {
                if (mapping != null) {
                    ClientRegistry.registerKeyBinding(mapping);
                }
            }
        });
    }

    private void onModifyBakingResult(ModelBakeEvent event) {
        BakedQuadRemap.clearSpriteCache(); // mryt233 改：新图集代次不复用旧精灵。
        if (modelRules.isEmpty()) {
            return;
        }
        // 1.20.1 ModifyBakingResult 不直接提供 textureGetter；在渲染/解析阶段按当前方块图集延迟取精灵。
        Function<ResourceLocation, TextureAtlasSprite> blockAtlas = tex ->
            Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(tex);
        for (Map.Entry<ResourceLocation, BakedModel> entry : event.getModelRegistry().entrySet()) {
            ResourceLocation rawId = entry.getKey();
            BakedModel current = entry.getValue();
            if (current == null || rawId == null) {
                continue;
            }
            ResourceLocation baseId = rawId instanceof ModelResourceLocation
                ? new ResourceLocation(rawId.getNamespace(), rawId.getPath())
                : rawId;
            if (baseId == null) {
                continue;
            }
            for (SwappableModelRule rule : modelRules) {
                if (rule.matches(baseId)) {
                    current = new ForgeSwappableModel(current, rule, blockAtlas);
                    entry.setValue(current);
                }
            }
        }
    }

    // mryt233 改（2026-11-19）：扩展属性只在平台侧复制，共享框架仍只依赖原版类型。
    static BakedQuad copyRemappedQuad(BakedQuad original, int[] vertices, TextureAtlasSprite target) {
        return new BakedQuad(vertices, -1, original.getDirection(), target, original.isShade());
    }

    private static final BakedQuadRemap.QuadFactory QUAD_FACTORY = ForgeClientContent::copyRemappedQuad;
    private static final ModelProperty<Object> SNAPSHOT_PROP = new ModelProperty<>();

    private static IModelData overlay(IModelData base, Object snapshot) {
        return new IModelData() {
            @Override public boolean hasProperty(ModelProperty<?> key) { return key==SNAPSHOT_PROP || base.hasProperty(key); }
            @SuppressWarnings("unchecked")
            @Override public <T> T getData(ModelProperty<T> key) { return key==SNAPSHOT_PROP ? (T)snapshot : base.getData(key); }
            @Override public <T> T setData(ModelProperty<T> key,T value) { return key==SNAPSHOT_PROP ? getData(key) : base.setData(key,value); }
        };
    }

    private static final class ForgeSwappableModel extends BakedModelWrapper<BakedModel> {
        private final SwappableModelRule rule;
        private final Function<ResourceLocation, TextureAtlasSprite> blockAtlas;
        private final BakedQuadRemap.ItemCache itemCache = new BakedQuadRemap.ItemCache();
        private final ItemOverrides itemOverrides;

        private ForgeSwappableModel(BakedModel originalModel, SwappableModelRule rule,
                                    Function<ResourceLocation, TextureAtlasSprite> blockAtlas) {
            super(originalModel);
            this.rule = rule;
            this.blockAtlas = blockAtlas;
            this.itemOverrides = new ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel world,
                                          LivingEntity entity) {
                    Map<TextureAtlasSprite, TextureAtlasSprite> swaps = rule.resolveSwaps(null, stack, null, blockAtlas);
                    if (swaps == null || swaps.isEmpty()) {
                        return originalModel;
                    }
                    return itemCache.getOrCreate(swaps, key -> new ForgeSwappableItemModel(originalModel, key));
                }
            };
        }

        // mryt233 改：本版是布尔 AO，沿用父包装器对当前状态和渲染层的委托。
        // 不以无参默认值覆盖显式 false；外砖与余烬仍分别保留原面 AO 与例外处理。

        @Override
        public IModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, IModelData tileData) {
            // mryt233 改：保留被包装模型派生的属性，再叠加本模组材质快照。
            IModelData input = tileData == null ? EmptyModelData.INSTANCE : tileData;
            IModelData base = originalModel.getModelData(level, pos, state, input);
            if (base == null) base = input;
            final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = level.getBlockEntity(pos)) instanceof MaterialRenderHost) {
                Object snap = ((MaterialRenderHost) orient$subject1[0]).materialRenderData();
                if (snap != null) {
                    return overlay(base, snap);
                }
            }
            return base;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand) {
            List<BakedQuad> remapped = BakedQuadRemap.remapQuads(originalModel.getQuads(state, side, rand),
                rule.resolveSwaps(null, null, state, blockAtlas), QUAD_FACTORY);
            return remapped;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand,
                                        IModelData data) {
            if (data == null) data = EmptyModelData.INSTANCE;
            Object snap = data.getData(SNAPSHOT_PROP);
            Map<TextureAtlasSprite, TextureAtlasSprite> swaps = rule.resolveSwaps(snap, null, state, blockAtlas);
            List<BakedQuad> remapped = BakedQuadRemap.remapQuads(
                originalModel.getQuads(state, side, rand, data), swaps, QUAD_FACTORY);
            return remapped;
        }

            @Override
        public TextureAtlasSprite getParticleTexture(IModelData data) {
            if (data == null) data = EmptyModelData.INSTANCE;
            TextureAtlasSprite s = rule.particleSprite(data.getData(SNAPSHOT_PROP), null, blockAtlas);
            return s != null ? s : super.getParticleTexture(data);
        }

        @Override
        public ItemOverrides getOverrides() {
            return itemOverrides;
        }
    }

    private static final class ForgeSwappableItemModel extends BakedModelWrapper<BakedModel> {
        private final Map<TextureAtlasSprite, TextureAtlasSprite> swaps;

        private ForgeSwappableItemModel(BakedModel originalModel,
                                        Map<TextureAtlasSprite, TextureAtlasSprite> swaps) {
            super(originalModel);
            this.swaps = swaps;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand) {
            return BakedQuadRemap.remapQuads(originalModel.getQuads(state, side, rand), swaps, QUAD_FACTORY);
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, Random rand,
                                        IModelData data) {
            return BakedQuadRemap.remapQuads(originalModel.getQuads(state, side, rand, data), swaps, QUAD_FACTORY);
        }

        @Override
        public BakedModel handlePerspective(TransformType context, PoseStack poseStack) {
            originalModel.handlePerspective(context, poseStack);
            return this;
        }

    }
}
