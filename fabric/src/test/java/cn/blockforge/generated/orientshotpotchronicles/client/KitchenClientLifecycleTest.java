// 作者：mryt233。无需开启游戏窗口，核对本地会话与配置写回。
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic;
import cn.blockforge.orient.framework.pure.ConfigStore;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class KitchenClientLifecycleTest {
    @BeforeAll static void bootstrap() { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }

    @Test void forfeitedSessionDoesNotReopenAndDisconnectResetsLocalState() throws Exception {
        var type = HotPotMinigameClient.class;
        var session = type.getDeclaredField("activeSession");
        var id = type.getDeclaredField("forfeitedId");
        var toast = type.getDeclaredField("toastText");
        for (var f : List.of(session, id, toast)) f.setAccessible(true);
        try {
            toast.set(null, "上一局");
            session.set(null, new HotPotMinigameClient.SessionState(7, BlockPos.ZERO,
                HotPotMinigameLogic.Mode.RUSH, false, null, 1, 20, 21, 4, "", "", List.of()));
            HotPotMinigameClient.clearLocalForfeit();
            assertEquals(7, id.getInt(null));
            HotPotMinigameClient.acceptServerJson("{\"kind\":\"session\",\"sessionId\":7}");
            assertNull(HotPotMinigameClient.activeSession());
        } finally {
            HotPotMinigameClient.onDisconnect();
        }
        assertEquals(-1, id.getInt(null));
        assertEquals("", toast.get(null));
    }

    @Test void savingAfterBackupUsesNewOpeningSnapshot(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve(HotPot.MOD_ID + ".json"), "{broken");
        Config.init(dir, false);
        try {
            var screen = new HotPotConfigScreen();
            var field = HotPotConfigScreen.class.getDeclaredField("atOpen");
            field.setAccessible(true);
            var before = Config.editableCopy();
            field.set(screen, before);
            var patch = new JsonObject();
            var crab = ConfigStore.make(patch, "loot");
            var fish = ConfigStore.make(crab, "crab_fishing");
            fish.addProperty("weight", 37);
            var first = Config.saveChanges(before, patch);
            assertEquals(ConfigStore.SaveStatus.WRITTEN, first.saveStatus());
            assertNotNull(first.backup());
            var finish = HotPotConfigScreen.class.getDeclaredMethod("finishSave", Config.Loaded.class);
            finish.setAccessible(true);
            finish.invoke(screen, first);
            fish.addProperty("weight", 22);
            assertEquals(ConfigStore.SaveStatus.FAILED, Config.saveChanges(before, patch).saveStatus());
            assertEquals(ConfigStore.SaveStatus.WRITTEN, Config.saveChanges((JsonObject) field.get(screen), patch).saveStatus());
            assertEquals(22, Config.lootCrabFishingWeight());
        } finally {
            Config.clearClient();
            Config.setServer(null);
        }
    }
}
