// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistryEntry;

/** Forge 36 给原版序列化器接口额外加了注册成员；共有内容不依赖这些成员。 */
final class ForgeRecipeSerializer<T extends Recipe<?>> extends ForgeRegistryEntry<RecipeSerializer<?>> implements RecipeSerializer<T> {
    private final RecipeSerializer<T> source;
    ForgeRecipeSerializer(RecipeSerializer<T> source) { this.source = source; }
    static <R extends Recipe<?>> ForgeRecipeSerializer<R> wrap(RecipeSerializer<R> source) {
        return new ForgeRecipeSerializer<R>(source);
    }
    @Override public T fromJson(ResourceLocation id, JsonObject data) { return source.fromJson(id,data); }
    @Override public T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) { return source.fromNetwork(id,buf); }
    @Override public void toNetwork(FriendlyByteBuf buf,T recipe) { source.toNetwork(buf,recipe); }
}
