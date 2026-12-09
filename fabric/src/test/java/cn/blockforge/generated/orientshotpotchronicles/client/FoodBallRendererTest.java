// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoodBallRendererTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void recognizesExactlyTheEighteenRegisteredItems() throws ReflectiveOperationException {
        List<String> fields = List.of(
            "BEEF_MEATBALL", "PORK_MEATBALL", "MUTTON_MEATBALL", "FISH_BALL",
            "CILANTRO_BEEF_MEATBALL", "CILANTRO_PORK_MEATBALL", "CILANTRO_MUTTON_MEATBALL", "CILANTRO_FISH_BALL",
            "COOKED_BEEF_MEATBALL", "COOKED_PORK_MEATBALL", "COOKED_MUTTON_MEATBALL", "COOKED_FISH_BALL",
            "COOKED_CILANTRO_BEEF_MEATBALL", "COOKED_CILANTRO_PORK_MEATBALL",
            "COOKED_CILANTRO_MUTTON_MEATBALL", "COOKED_CILANTRO_FISH_BALL", "SHRIMP_PASTE", "COOKED_SHRIMP_PASTE"
        );
        // 没有加载器注册回调的单测中，用互不相同的已注册物品替代字段，最后还原。
        List<Item> standIns = List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.COD,
            Items.CARROT, Items.POTATO, Items.BEETROOT, Items.APPLE,
            Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_COD,
            Items.BAKED_POTATO, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_SALMON,
            Items.SALMON, Items.TROPICAL_FISH);
        var originals = new LinkedHashMap<Field, Item>();
        try {
            for (int i = 0; i < fields.size(); i++) {
                Field field = HotPotContent.class.getField(fields.get(i));
                originals.put(field, (Item) field.get(null));
                field.set(null, standIns.get(i));
                assertTrue(FoodBallRenderer.isBall(standIns.get(i)), fields.get(i));
                assertTrue(FoodBallRenderer.isBall(new ItemStack(standIns.get(i))), fields.get(i));
            }
            long matched = BuiltInRegistries.ITEM.stream().filter(FoodBallRenderer::isBall).count();
            assertEquals(18, matched);
            assertFalse(FoodBallRenderer.isBall(Items.SLIME_BALL));
            assertFalse(FoodBallRenderer.isBall(new ItemStack(Items.SNOWBALL)));
            assertFalse(FoodBallRenderer.isBall(ItemStack.EMPTY));
            assertFalse(FoodBallRenderer.isBall((Item) null));
        } finally {
            for (var entry : originals.entrySet()) entry.getKey().set(null, entry.getValue());
        }
    }

    @Test
    void fourBoxesAreCenteredAndSpanSixPixelsInEveryAxis() {
        assertEquals(List.of(
            new FoodBallRenderer.Box(6, 5, 6, 10, 11, 10),
            new FoodBallRenderer.Box(5, 6, 6, 11, 10, 10),
            new FoodBallRenderer.Box(6, 6, 5, 10, 10, 11),
            new FoodBallRenderer.Box(5.5F, 5.5F, 5.5F, 10.5F, 10.5F, 10.5F)
        ), FoodBallRenderer.BOXES);
        float[] min = {16, 16, 16};
        float[] max = {0, 0, 0};
        for (var box : FoodBallRenderer.BOXES) {
            float[] low = {box.x0(), box.y0(), box.z0()};
            float[] high = {box.x1(), box.y1(), box.z1()};
            for (int i = 0; i < 3; i++) {
                assertEquals(8F, (low[i] + high[i]) / 2);
                min[i] = Math.min(min[i], low[i]);
                max[i] = Math.max(max[i], high[i]);
            }
        }
        assertEquals(6D / 16D, FoodBallRenderer.DIAMETER);
        for (int i = 0; i < 3; i++) assertEquals(FoodBallRenderer.DIAMETER, (max[i] - min[i]) / 16F);
    }
}
