// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.loader.RegistrationApi;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

/** 两个加载器共用的厨具与操作音效。随机音轨由客户端的 sounds.json 处理。 */
public final class HotPotSounds {
    // mryt233 改：旧独立服没有音效的客户端 ID getter，由注册和构造共用固定 ID。
    private static final ResourceLocation BOARD_POUND_ID = HotPot.id("board_pound");
    private static final ResourceLocation CUP_CHEERS_ID = HotPot.id("cup_cheers");
    static final SoundEvent BOARD_POUND = new SoundEvent(BOARD_POUND_ID);
    static final SoundEvent CUP_CHEERS = new SoundEvent(CUP_CHEERS_ID);

    private HotPotSounds() { }

    public static void register(RegistrationApi registration) {
        register(registration.sounds()::register);
    }

    public static void register(java.util.function.BiConsumer<ResourceLocation, SoundEvent> sink) {
        sink.accept(BOARD_POUND_ID, BOARD_POUND);
        sink.accept(CUP_CHEERS_ID, CUP_CHEERS);
    }

    static float pitch(Level world, float spread) {
        return 1.0F + (2.0F * world.getRandom().nextFloat() - 1.0F) * spread;
    }
}
