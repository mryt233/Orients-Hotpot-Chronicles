// mryt233 改：0.4.2-beta 适配 26.1。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

/** 两个加载器共用的厨具与操作音效。随机音轨由客户端的 sounds.json 处理。 */
public final class HotPotSounds {
    // mryt233 改：试听后只保留捣制和干杯。
    static final SoundEvent BOARD_POUND = sound("board_pound");
    static final SoundEvent CUP_CHEERS = sound("cup_cheers");

    private static final List<SoundEvent> EVENTS = List.of(BOARD_POUND, CUP_CHEERS);

    private HotPotSounds() { }

    private static SoundEvent sound(String id) {
        return SoundEvent.createVariableRangeEvent(HotPot.id(id));
    }

    public static void register(BiConsumer<Identifier, SoundEvent> sink) {
        for (SoundEvent event : EVENTS) {
            sink.accept(event.location(), event);
        }
    }

    static float pitch(Level world, float spread) {
        return 1.0F + (2.0F * world.getRandom().nextFloat() - 1.0F) * spread;
    }
}
