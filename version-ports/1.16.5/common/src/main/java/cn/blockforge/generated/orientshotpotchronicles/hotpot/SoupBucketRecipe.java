// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.loader.RegistrationApi;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** 汤底桶保留水桶，不额外生成空桶；其余行为沿用无序合成。作者：mryt233 */
public class SoupBucketRecipe extends ShapelessRecipe {
    public static final Serializer SERIALIZER = new Serializer();

    public SoupBucketRecipe(ResourceLocation id, ShapelessRecipe base) {
        super(id, recipeGroup(base), base.getResultItem(), base.getIngredients());
    }

    private static String recipeGroup(ShapelessRecipe base) {
        if (base instanceof cn.blockforge.orient.framework.compat.mixin.ShapelessRecipeGroupAccessor) {
            return ((cn.blockforge.orient.framework.compat.mixin.ShapelessRecipeGroupAccessor) base).orient$getGroup();
        }
        // 无加载器的单测运行在合并映射中，可直接读取；双端游戏由上面的访问器读取。
        return base.getGroup();
    }

    // mryt233 改（2026-11-10）：登记由内容模块传入的注册能力完成，保留旧入口。
    public static void register() {
        register(Framework.platform().registration());
    }

    public static void register(RegistrationApi registration) {
        registration.recipeSerializers().register(HotPot.id("soup_bucket"), SERIALIZER);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        NonNullList<ItemStack> out = super.getRemainingItems(input);
        for (int i = 0; i < out.size(); i++) {
            if (cn.blockforge.orient.framework.compat.LegacyGame.is(input.getItem(i), Items.WATER_BUCKET)) {
                out.set(i, ItemStack.EMPTY);
            }
        }
        return out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return cn.blockforge.orient.framework.compat.RecipeRegistrations.serializer(SERIALIZER);
    }

    public static final class Serializer implements RecipeSerializer<SoupBucketRecipe> {
        private final ShapelessRecipe.Serializer delegate = new ShapelessRecipe.Serializer();

        @Override
        public SoupBucketRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new SoupBucketRecipe(id, delegate.fromJson(id, json));
        }

        @Override
        public SoupBucketRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new SoupBucketRecipe(id, delegate.fromNetwork(id, buffer));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SoupBucketRecipe recipe) {
            delegate.toNetwork(buffer, recipe);
        }
    }
}
