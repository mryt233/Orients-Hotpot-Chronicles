// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.loader.RegistrationApi;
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

    static void register(RegistrationApi registration) {
        register(registration.sounds()::register);
    }

    public static void register(java.util.function.BiConsumer<net.minecraft.resources.ResourceLocation, SoundEvent> sink) {
        for (SoundEvent event : EVENTS) {
            sink.accept(event.getLocation(), event);
        }
    }

    static float pitch(Level world, float spread) {
        return 1.0F + (2.0F * world.getRandom().nextFloat() - 1.0F) * spread;
    }
}
