// 作者：mryt233
package cn.blockforge.orient.framework.loader;

// mryt233 改（2026-11-10）：第三批 3C 补充平台能力。

import cn.blockforge.orient.framework.compat.ItemDataKey;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.Supplier;

/** 分域注册能力：每个 registrar 只在其注册表窗口内生效；平台负责窗口与去重预检。作者：mryt233 */
public interface RegistrationApi {
    ItemRegistrar items();

    BlockRegistrar blocks();

    BlockEntityRegistrar blockEntities();

    MenuRegistrar menus();

    ComponentRegistrar components();

    CreativeTabRegistrar creativeTabs();

    EntityRegistrar entityTypes();

    interface ItemRegistrar {
        <T extends Item> T register(ResourceLocation id, T item);
    }

    interface BlockRegistrar {
        <T extends Block> T register(ResourceLocation id, T block);
    }

    interface BlockEntityRegistrar {
        <T extends BlockEntity> BlockEntityType<T> register(ResourceLocation id,
                                                            BlockEntityFactory<T> factory,
                                                            Block... blocks);
    }

    /** 平台负责把额外数据（方块坐标）编解码到客户端。 */
    @FunctionalInterface
    interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int syncId, Inventory inventory, BlockPos pos);
    }

    interface MenuRegistrar {
        <T extends AbstractContainerMenu> MenuType<T> register(ResourceLocation id, MenuFactory<T> factory);
    }

    @FunctionalInterface
    interface BlockEntityFactory<T extends BlockEntity> {
        T create();
    }

    interface ComponentRegistrar {
        <T> ItemDataKey<T> register(ResourceLocation id, ItemDataKey<T> type);
    }

    @FunctionalInterface
    interface CreativeTabContent {
        // mryt233 改：旧版创造栏在 fillItemList 阶段填充，对内容模块只暴露追加入口。
        void fill(java.util.function.Consumer<net.minecraft.world.level.ItemLike> output);
    }

    interface CreativeTabRegistrar {
        CreativeModeTab register(ResourceLocation id, Component title, Supplier<ItemStack> icon,
                                 CreativeTabContent content);
    }

    interface EntityRegistrar {
        <T extends Entity> EntityType<T> register(ResourceLocation id, EntityType<T> type);
    }

    // 新方法保留默认实现，旧平台实现的二进制契约保持不变。
    default RecipeSerializerRegistrar recipeSerializers() {
        throw new UnsupportedOperationException("recipeSerializers requires Runtime 0.1.5");
    }

    interface RecipeSerializerRegistrar {
        <T extends RecipeSerializer<?>> T register(ResourceLocation id, T value);
    }

    default RecipeTypeRegistrar recipeTypes() {
        throw new UnsupportedOperationException("recipeTypes requires Runtime 0.1.5");
    }

    interface RecipeTypeRegistrar {
        <T extends RecipeType<?>> T register(ResourceLocation id, T value);
    }

    default CriterionRegistrar criteria() {
        throw new UnsupportedOperationException("criteria requires Runtime 0.1.5");
    }

    interface CriterionRegistrar {
        <T extends CriterionTrigger<?>> T register(ResourceLocation id, T value);
    }

    default SoundRegistrar sounds() {
        throw new UnsupportedOperationException("sounds requires Runtime 0.1.5");
    }

    interface SoundRegistrar {
        SoundEvent register(ResourceLocation id, SoundEvent value);
    }

    default ParticleRegistrar particles() {
        throw new UnsupportedOperationException("particles requires Runtime 0.1.5");
    }

    interface ParticleRegistrar {
        <T extends ParticleType<?>> T register(ResourceLocation id, T value);
    }

    default FoliagePlacerRegistrar foliagePlacers() {
        throw new UnsupportedOperationException("foliagePlacers requires Runtime 0.2.2");
    }

    interface FoliagePlacerRegistrar {
        <P extends FoliagePlacer> FoliagePlacerType<P> register(ResourceLocation id, Codec<P> codec);
    }
}
