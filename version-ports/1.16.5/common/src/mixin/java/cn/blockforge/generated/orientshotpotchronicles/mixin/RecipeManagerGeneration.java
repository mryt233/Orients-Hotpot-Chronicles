// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RecipeGenerationView;
import cn.blockforge.orient.framework.loader.Framework;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerGeneration implements RecipeGenerationView {
    @Shadow private Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> recipes;
    @Override public Object hotpot$generation() { return recipes; }

    // mryt233 改：两端只预检本模组显式标记的可选配方；正常配方仍交原版解析及报错。
    @ModifyVariable(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
        at = @At("HEAD"), argsOnly = true)
    private Map<ResourceLocation, JsonElement> hotpot$skipUnavailable(Map<ResourceLocation, JsonElement> input) {
        Map<ResourceLocation, JsonElement> filtered = null;
        for (Map.Entry<ResourceLocation, JsonElement> entry : input.entrySet()) {
            if (!HotPot.MOD_ID.equals(entry.getKey().getNamespace()) || !entry.getValue().isJsonObject()) continue;
            JsonObject recipe = entry.getValue().getAsJsonObject();
            if (!recipe.has("hotpot:requires") || hotpot$requirementsMet(recipe)) continue;
            if (filtered == null) filtered = new LinkedHashMap<>(input);
            filtered.remove(entry.getKey());
        }
        return filtered == null ? input : filtered;
    }

    private static boolean hotpot$requirementsMet(JsonObject recipe) {
        JsonObject required = recipe.getAsJsonObject("hotpot:requires");
        for (JsonElement name : required.getAsJsonArray("mods")) {
            if (!Framework.platform().isModLoaded(name.getAsString())) return false;
        }
        for (JsonElement name : required.getAsJsonArray("items")) {
            if (!Registry.ITEM.containsKey(new ResourceLocation(name.getAsString()))) return false;
        }
        return Registry.RECIPE_SERIALIZER.getOptional(new ResourceLocation(recipe.get("type").getAsString())).isPresent();
    }
}
