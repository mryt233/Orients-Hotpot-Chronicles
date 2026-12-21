// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.pure.ConfigStore;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigSaveTest {
    @org.junit.jupiter.api.AfterEach void reset() { Config.clearClient(); Config.setServer(null); }
    @TempDir
    Path directory;

    private JsonObject edited() {
        JsonObject values = new JsonObject();
        JsonObject client = new JsonObject();
        client.addProperty("particle_intensity", 37);
        values.add("client", client);
        return values;
    }

    @Test
    void failedWriteKeepsLastGoodSnapshot() throws IOException {
        Path blocked = directory.resolve("blocked");
        Files.writeString(blocked, "keep");
        Config.init(blocked, true);
        int old = Config.particleIntensity();
        long before = Config.revision();
        Config.Loaded saved = Config.saveAndReload(edited());
        assertEquals(ConfigStore.SaveStatus.FAILED, saved.saveStatus());
        assertEquals(before, Config.revision());
        // mryt233 改：写入失败只向玩家返回本地化提示，不拼接文件系统异常。
        assertEquals("text.orients_hotpot_chronicles.config.msg.write_retry", saved.reason());
        assertFalse(saved.saveReason().getString().contains(blocked.toString()));
        assertTrue(saved.saveReason().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents);
        assertEquals(old, Config.particleIntensity());
        assertEquals("keep", Files.readString(blocked));
    }

    @Test void staleEditCannotOverrideNewerValueAndPresetKeepsUnrelatedFields() throws IOException {
        Config.init(directory, true);
        var file = directory.resolve(HotPot.MOD_ID+".json");
        Files.writeString(file, "{\"client\":{\"particle_intensity\":77}}");
        var original = Config.editableCopy();
        Files.writeString(file, "{\"client\":{\"particle_intensity\":21}}");
        var stale = Config.saveChanges(original, edited());
        assertEquals(ConfigStore.SaveStatus.FAILED, stale.saveStatus());
        assertTrue(stale.saveReason().getString().contains("已在别处修改"));
        assertEquals(ConfigStore.SaveStatus.WRITTEN, Config.switchMode(Config.MODE_SIMPLE).saveStatus());
        assertEquals(21, Config.particleIntensity());
    }

    @Test void runningReloadRejectsBadDocumentAndConflictingFields() throws IOException {
        Config.init(directory, true);
        HotPotCooking.cookRevision();
        Config.rememberTofuCooking(HotPotContent.TOFU_COOK_TICKS, HotPotContent.TOFU_OVERCOOK_TICKS);
        var target = directory.resolve(HotPot.MOD_ID+".json");
        Files.writeString(target, "{\"loot\":{\"crab_fishing\":{\"weight\":37}}}");
        Config.reload();
        assertEquals(37, Config.lootCrabFishingWeight());
        long valid = Config.revision();
        Config.reload();
        assertEquals(valid, Config.revision());
        for (var input : java.util.List.of("{bad", "[]", "x".repeat(65537),
                "{\"cooking\":{\"tofu_cook_ticks\":800,\"tofu_overcook_ticks\":700}}",
                "{\"minigame\":{\"rhythm_perfect_ms\":140,\"rhythm_good_ms\":80}}")) {
            Files.writeString(target, input);
            assertEquals(ConfigStore.SaveStatus.FAILED, Config.reload().saveStatus(), input.substring(0, Math.min(60, input.length())));
            assertEquals(37, Config.lootCrabFishingWeight());
            assertEquals(valid, Config.revision());
            assertEquals(input, Files.readString(target));
        }
    }

    @Test
    void invalidOriginalIsBackedUpBeforeNewConfigIsSaved() throws IOException {
        Path file = directory.resolve("orients_hotpot_chronicles.json");
        byte[] original = "{broken".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(file, original);
        Config.init(directory, true);
        Config.Loaded saved = Config.saveAndReload(edited());
        assertEquals(ConfigStore.SaveStatus.WRITTEN, saved.saveStatus());
        assertArrayEquals(original, Files.readAllBytes(saved.backup()));
        assertTrue(saved.backup().getFileName().toString().startsWith("orients_hotpot_chronicles.json.broken-"));
        assertEquals(37, Config.particleIntensity());
        assertTrue(Files.readString(file).contains("particle_intensity"));
    }
}
