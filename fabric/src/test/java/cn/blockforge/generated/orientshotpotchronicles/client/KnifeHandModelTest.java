// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.EnumSet;
import java.util.HexFormat;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KnifeHandModelTest {
    private static final String ROOT = "/assets/orients_hotpot_chronicles/";

    private static BakedModel baked(ItemOverrides overrides) {
        return (BakedModel) Proxy.newProxyInstance(BakedModel.class.getClassLoader(), new Class<?>[]{BakedModel.class},
            (object, method, args) -> {
                if (method.getName().equals("getOverrides")) return overrides;
                throw new AssertionError(method);
            });
    }

    private static BlockModel model(String name) throws Exception {
        try (var in = KnifeHandModelTest.class.getResourceAsStream(ROOT + "models/item/" + name + ".json")) {
            assertNotNull(in);
            return BlockModel.fromStream(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
    }

    private static void checkImage(BlockModel model, String texture, String digest) throws Exception {
        assertEquals("orients_hotpot_chronicles:item/" + texture, model.getMaterial("layer0").texture().toString());
        try (var in = KnifeHandModelTest.class.getResourceAsStream(ROOT + "textures/item/" + texture + ".png")) {
            assertNotNull(in);
            assertEquals(digest, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));
        }
    }

    @Test void onlyFourHandContextsResolveHandArtAndGuiNeverInheritsIt() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var old = HotPotContent.KITCHEN_KNIFE;
        try {
            // 无加载器注册的单测用已注册工具占位，模型数据与谓词解析均用真实实现。
            HotPotContent.KITCHEN_KNIFE = Items.IRON_AXE;
            KnifeHandModel.register();
            var icon = model("iron_kitchen_knife");
            var hand = model("iron_kitchen_knife_in_hand");
            checkImage(icon, "iron_kitchen_knife", "17794efb20d5ff80114873552f27963e454c5e62f232fa966282d38e9d60596c");
            checkImage(hand, "hand/iron_kitchen_knife_in_hand", "a73e058f6825d6e2273fa3700a702b2b1f06670c16606ef18ccf6d8ce6efde96");
            var stack = new ItemStack(Items.IRON_AXE);
            stack.setDamageValue(17);
            var contexts = EnumSet.of(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,
                ItemDisplayContext.THIRD_PERSON_LEFT_HAND, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
            for (int reload = 0; reload < 2; reload++) {
                BakedModel a = baked(ItemOverrides.EMPTY);
                var baker = new ModelBaker() {
                    public BlockModel getModel(ResourceLocation key) {
                        assertEquals("orients_hotpot_chronicles:item/iron_kitchen_knife_in_hand", key.toString());
                        return hand;
                    }
                    public BakedModel bake(ResourceLocation key, ModelState state) { getModel(key); return a; }
                };
                var overrides = new ItemOverrides(baker, icon, icon.getOverrides());
                BakedModel b = baked(overrides);
                for (var context : ItemDisplayContext.values()) {
                    assertSame(b, overrides.resolve(b, stack, null, null, 123));
                    assertSame(contexts.contains(context) ? a : b, KnifeHandModel.select(b, stack, context), context.name());
                    assertSame(b, KnifeHandModel.select(b, stack, ItemDisplayContext.GUI));
                    assertSame(b, KnifeHandModel.select(b, new ItemStack(Items.STICK), context));
                    assertEquals(17, stack.getDamageValue());
                }
            }
        } finally {
            HotPotContent.KITCHEN_KNIFE = old;
        }
    }
}
