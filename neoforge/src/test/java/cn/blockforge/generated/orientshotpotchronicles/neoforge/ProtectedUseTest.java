// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import net.minecraft.world.InteractionResult;
import net.neoforged.neoforge.common.util.TriState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProtectedUseTest {
    @Test void deniedInteractionsNeverMutateWorldOrInventory() {
        for (boolean canceled : new boolean[]{true, false}) {
            for (var block : TriState.values()) for (var item : TriState.values()) {
                int[] state = {0, 8};
                HotPotNeoForge.protectedUse(canceled, block, item, () -> {
                    state[0]++; state[1]--; return InteractionResult.SUCCESS;
                });
                assertArrayEquals(canceled || block == TriState.FALSE || item == TriState.FALSE
                    ? new int[]{0, 8} : new int[]{1, 7}, state);
            }
        }
    }
}
