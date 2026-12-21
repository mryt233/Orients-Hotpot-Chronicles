// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-10）：第三批 3C 补充平台能力。

import cn.blockforge.orient.framework.compat.ItemDataKey;
import cn.blockforge.orient.framework.compat.mixin.CriteriaTriggersAccessor;
import cn.blockforge.orient.framework.loader.RegistrationApi;
import cn.blockforge.orient.framework.pure.RegistrationGuard;
import cn.blockforge.orient.framework.pure.RegistrationWindow;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.network.IContainerFactory;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Forge 通用注册实现：对象立即构造、按注册表排队，在各自 RegisterEvent 窗口内落地。
 * 重复 id 预检失败即停（与 Fabric 行为统一）。属于框架 Runtime，不含内容业务。作者：mryt233
 *
 * <p>mryt233 改（2026-11-01，前置检查 F1）：某个注册表的 RegisterEvent 过了以后再登记，以前会进队列但永远不注册、
 * 也不报错；现在每个注册表落地后关窗，之后再登记直接抛出带 id 的异常（与「注册失败即停」一致）。</p>
 */
public final class ForgeRegistrationApi implements RegistrationApi {
    private static final class Entry<T> {
        private final net.minecraft.resources.ResourceLocation id;
        private final T value;
        private final java.lang.String owner;
        private Entry(net.minecraft.resources.ResourceLocation id, T value, java.lang.String owner) {
            this.id = id;
            this.value = value;
            this.owner = owner;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public T value() { return value; }
        public java.lang.String owner() { return owner; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Entry value = (Entry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(value, value.value) && java.util.Objects.equals(owner, value.owner);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(value);
            hash = 31 * hash + java.util.Objects.hashCode(owner);
            return hash;
        }
        @Override public String toString() { return "Entry[" + "id=" + id + ", value=" + value + ", owner=" + owner + "]"; }

    }

    private final RegistrationWindow window = new RegistrationWindow();

    private void requireOpen(ResourceKey<?> registry, ResourceLocation id) {
        Registry<?> target = Registry.REGISTRY.get(registry.location());
        window.claim(registry.location().toString(), id.toString(),
            RegistrationGuard.owner(id.getNamespace()), target != null && target.keySet().contains(id));
    }

    private static <T> T requireValue(ResourceKey<?> registry, ResourceLocation id, T value) {
        if (value == null) {
            throw RegistrationGuard.failure(registry.location().toString(), id.toString(),
                RegistrationGuard.owner(id.getNamespace()), "declare", new NullPointerException("null entry"));
        }
        return value;
    }

    void closeNonRegistryWindows() {
        window.close("minecraft:trigger_type");
        window.close("orient:item_data");
    }

    private final List<Entry<Item>> items = new ArrayList<>();
    private final List<Entry<Block>> blocks = new ArrayList<>();
    private final List<Entry<BlockEntityType<?>>> blockEntities = new ArrayList<>();
    private final List<Entry<MenuType<?>>> menus = new ArrayList<>();
    private final List<Entry<EntityType<?>>> entities = new ArrayList<>();
    private final List<Entry<RecipeSerializer<?>>> recipeSerializers = new ArrayList<>();
    private final List<Entry<RecipeType<?>>> recipeTypes = new ArrayList<>();
    private final List<Entry<SoundEvent>> sounds = new ArrayList<>();
    private final List<Entry<ParticleType<?>>> particles = new ArrayList<>();
    private final List<Entry<FoliagePlacerType<?>>> foliagePlacers = new ArrayList<>();

    void queueRecipeSerializer(ResourceLocation id, RecipeSerializer<?> serializer) {
        recipeSerializers().register(id, serializer);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private <T> void flush(RegistryEvent.Register<?> event, ResourceKey<?> key, List<Entry<T>> queue) {
        IForgeRegistry registry = event.getRegistry();
        for (Entry<T> entry : queue) {
            String name = key.location().toString();
            try {
                RegistrationGuard.requireAbsent(registry.containsKey(entry.id()), name, entry.id().toString(), entry.owner());
                IForgeRegistryEntry value = (IForgeRegistryEntry) entry.value();
                value.setRegistryName(entry.id());
                registry.register(value);
            } catch (RuntimeException failure) {
                throw RegistrationGuard.failure(name, entry.id().toString(), entry.owner(), "register", failure);
            }
        }
        queue.clear();
        window.close(key.location().toString());
    }

    void onRegisterEvent(RegistryEvent.Register<?> event) {
        ResourceLocation key = event.getName();
        if (Registry.ITEM_REGISTRY.location().equals(key)) {
            flush(event, Registry.ITEM_REGISTRY, items);
        } else if (Registry.BLOCK_REGISTRY.location().equals(key)) {
            flush(event, Registry.BLOCK_REGISTRY, blocks);
        } else if (Registry.BLOCK_ENTITY_TYPE_REGISTRY.location().equals(key)) {
            flush(event, Registry.BLOCK_ENTITY_TYPE_REGISTRY, blockEntities);
        } else if (Registry.MENU_REGISTRY.location().equals(key)) {
            flush(event, Registry.MENU_REGISTRY, menus);
        } else if (Registry.ENTITY_TYPE_REGISTRY.location().equals(key)) {
            flush(event, Registry.ENTITY_TYPE_REGISTRY, entities);
        } else if (Registry.RECIPE_SERIALIZER_REGISTRY.location().equals(key)) {
            flush(event, Registry.RECIPE_SERIALIZER_REGISTRY, recipeSerializers);
        } else if (Registry.SOUND_EVENT_REGISTRY.location().equals(key)) {
            flush(event, Registry.SOUND_EVENT_REGISTRY, sounds);
        } else if (Registry.PARTICLE_TYPE_REGISTRY.location().equals(key)) {
            flush(event, Registry.PARTICLE_TYPE_REGISTRY, particles);
        } else if (Registry.FOLIAGE_PLACER_TYPE_REGISTRY.location().equals(key)) {
            flush(event, Registry.FOLIAGE_PLACER_TYPE_REGISTRY, foliagePlacers);
        }
    }

    void completeVanillaRegistrations() {
        for (Entry<RecipeType<?>> entry : recipeTypes) Registry.register(Registry.RECIPE_TYPE, entry.id(), entry.value());
        recipeTypes.clear();
        window.close(Registry.RECIPE_TYPE_REGISTRY.location().toString());
    }

    @Override
    public ItemRegistrar items() {
        return new ItemRegistrar() {
            @Override
            public <T extends Item> T register(ResourceLocation id, T item) {
                requireOpen(Registry.ITEM_REGISTRY, id);
                T checked = requireValue(Registry.ITEM_REGISTRY, id, item);
                items.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public BlockRegistrar blocks() {
        return new BlockRegistrar() {
            @Override
            public <T extends Block> T register(ResourceLocation id, T block) {
                requireOpen(Registry.BLOCK_REGISTRY, id);
                T checked = requireValue(Registry.BLOCK_REGISTRY, id, block);
                blocks.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public BlockEntityRegistrar blockEntities() {
        return new BlockEntityRegistrar() {
            @Override
            public <T extends BlockEntity> BlockEntityType<T> register(ResourceLocation id,
                                                                       BlockEntityFactory<T> factory,
                                                                       Block... blockArray) {
                requireOpen(Registry.BLOCK_ENTITY_TYPE_REGISTRY, id);
                BlockEntityType<T> type = BlockEntityType.Builder.of(factory::create, blockArray).build(null);
                blockEntities.add(new Entry<>(id, type, RegistrationGuard.owner(id.getNamespace())));
                return type;
            }
        };
    }

    @Override
    public MenuRegistrar menus() {
        return new MenuRegistrar() {
            @Override
            public <T extends AbstractContainerMenu> MenuType<T> register(ResourceLocation id, MenuFactory<T> factory) {
                requireOpen(Registry.MENU_REGISTRY, id);
                MenuType<T> type = IForgeContainerType.create((IContainerFactory<T>)
                    (syncId, inventory, data) -> factory.create(syncId, inventory, data.readBlockPos()));
                menus.add(new Entry<>(id, type, RegistrationGuard.owner(id.getNamespace())));
                return type;
            }
        };
    }

    @Override
    public ComponentRegistrar components() {
        return new ComponentRegistrar() {
            @Override
            public <T> ItemDataKey<T> register(ResourceLocation id, ItemDataKey<T> type) {
                window.claim("orient:item_data", id.toString(), RegistrationGuard.owner(id.getNamespace()), false);
                return Objects.requireNonNull(type);
            }
        };
    }

    @Override
    public CreativeTabRegistrar creativeTabs() {
        return (id, title, icon, content) -> new CreativeModeTab(id.toString().replace(':', '.')) {
            @Override public net.minecraft.world.item.ItemStack makeIcon() { return icon.get(); }
            @Override public net.minecraft.network.chat.Component getDisplayName() { return title; }
            @Override public void fillItemList(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> stacks) {
                content.fill(item -> stacks.add(new net.minecraft.world.item.ItemStack(item)));
            }
        };
    }

    @Override
    public EntityRegistrar entityTypes() {
        return new EntityRegistrar() {
            @Override
            public <T extends Entity> EntityType<T> register(ResourceLocation id, EntityType<T> type) {
                requireOpen(Registry.ENTITY_TYPE_REGISTRY, id);
                EntityType<T> checked = requireValue(Registry.ENTITY_TYPE_REGISTRY, id, type);
                entities.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public RecipeSerializerRegistrar recipeSerializers() {
        return new RecipeSerializerRegistrar() {
            @Override
            public <T extends RecipeSerializer<?>> T register(ResourceLocation id, T value) {
                requireOpen(Registry.RECIPE_SERIALIZER_REGISTRY, id);
                T checked = requireValue(Registry.RECIPE_SERIALIZER_REGISTRY, id, value);
                ForgeRecipeSerializer<?> adapter = ForgeRecipeSerializer.wrap((RecipeSerializer<?>) checked);
                cn.blockforge.orient.framework.compat.RecipeRegistrations.link(checked, adapter);
                recipeSerializers.add(new Entry<>(id, adapter, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public RecipeTypeRegistrar recipeTypes() {
        return new RecipeTypeRegistrar() {
            @Override
            public <T extends RecipeType<?>> T register(ResourceLocation id, T value) {
                requireOpen(Registry.RECIPE_TYPE_REGISTRY, id);
                T checked = requireValue(Registry.RECIPE_TYPE_REGISTRY, id, value);
                recipeTypes.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public CriterionRegistrar criteria() {
        return new CriterionRegistrar() {
            @Override
            public <T extends CriterionTrigger<?>> T register(ResourceLocation id, T value) {
                String owner = RegistrationGuard.owner(id.getNamespace());
                String key = "minecraft:trigger_type";
                window.claim(key, id.toString(), owner, CriteriaTriggers.getCriterion(id) != null);
                try {
                    return CriteriaTriggersAccessor.register(Objects.requireNonNull(value));
                } catch (RuntimeException error) {
                    throw RegistrationGuard.failure(key, id.toString(), owner, "register", error);
                }
            }
        };
    }

    @Override
    public SoundRegistrar sounds() {
        return new SoundRegistrar() {
            @Override
            public SoundEvent register(ResourceLocation id, SoundEvent value) {
                requireOpen(Registry.SOUND_EVENT_REGISTRY, id);
                SoundEvent checked = requireValue(Registry.SOUND_EVENT_REGISTRY, id, value);
                sounds.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public ParticleRegistrar particles() {
        return new ParticleRegistrar() {
            @Override
            public <T extends ParticleType<?>> T register(ResourceLocation id, T value) {
                requireOpen(Registry.PARTICLE_TYPE_REGISTRY, id);
                T checked = requireValue(Registry.PARTICLE_TYPE_REGISTRY, id, value);
                particles.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }

    @Override
    public FoliagePlacerRegistrar foliagePlacers() {
        return new FoliagePlacerRegistrar() {
            @Override
            public <P extends FoliagePlacer> FoliagePlacerType<P> register(ResourceLocation id, Codec<P> codec) {
                requireOpen(Registry.FOLIAGE_PLACER_TYPE_REGISTRY, id);
                FoliagePlacerType<P> checked = requireValue(Registry.FOLIAGE_PLACER_TYPE_REGISTRY, id,
                    new FoliagePlacerType<>(Objects.requireNonNull(codec, "codec")));
                foliagePlacers.add(new Entry<>(id, checked, RegistrationGuard.owner(id.getNamespace())));
                return checked;
            }
        };
    }
}
