// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

import cn.blockforge.orient.framework.loader.RuntimeEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Forge 游戏事件适配。 */
final class ForgeRuntimeEvents implements RuntimeEvents {
    @Override
    public void onServerStarting(Consumer<MinecraftServer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((FMLServerStartingEvent e) -> callback.accept(e.getServer()));
    }

    @Override
    public void onServerStopped(Consumer<MinecraftServer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((FMLServerStoppedEvent e) -> callback.accept(e.getServer()));
    }

    @Override
    public void beforeBlockBreak(BlockBreak callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = e.getWorld()) instanceof Level
                && callback.cancel(((Level) orient$subject1[0]), e.getPlayer(), e.getPos(), e.getState(), ((Level) orient$subject1[0]).getBlockEntity(e.getPos()))) {
                e.setCanceled(true);
            }
        });
    }

    @Override
    public void onChunkLoad(BiConsumer<ServerLevel, LevelChunk> callback) {
        Objects.requireNonNull(callback);
        final class Pending {
        private final net.minecraft.server.level.ServerLevel level;
        private final net.minecraft.world.level.ChunkPos pos;
        Pending(net.minecraft.server.level.ServerLevel level, net.minecraft.world.level.ChunkPos pos) {
            this.level = level;
            this.pos = pos;
        }
        public net.minecraft.server.level.ServerLevel level() { return level; }
        public net.minecraft.world.level.ChunkPos pos() { return pos; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Pending value = (Pending) other;
            return true && java.util.Objects.equals(level, value.level) && java.util.Objects.equals(pos, value.pos);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(level);
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            return hash;
        }
        @Override public String toString() { return "Pending[" + "level=" + level + ", pos=" + pos + "]"; }

        }
        Queue<Pending> pending = new ConcurrentLinkedQueue<>();
        MinecraftForge.EVENT_BUS.addListener((ChunkEvent.Load e) -> {
            final Object[] orient$subject2 = new Object[1];
final Object[] orient$subject3 = new Object[1];
if ((orient$subject2[0] = e.getWorld()) instanceof ServerLevel && (orient$subject3[0] = e.getChunk()) instanceof LevelChunk) {
                pending.add(new Pending(((ServerLevel) orient$subject2[0]), ((LevelChunk) orient$subject3[0]).getPos()));
            }
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) {
                return;
            }
            MinecraftServer server = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
            Pending entry;
            while ((entry = pending.poll()) != null) {
                if (entry.level().getServer() != server) {
                    continue;
                }
                LevelChunk loaded = entry.level().getChunkSource().getChunkNow(entry.pos().x, entry.pos().z);
                if (loaded != null) {
                    callback.accept(entry.level(), loaded);
                }
            }
        });
        MinecraftForge.EVENT_BUS.addListener((FMLServerStoppingEvent e) ->
            pending.removeIf(entry -> entry.level().getServer() == e.getServer()));
    }

    @Override
    public void onCommands(CommandRegistration callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) ->
            callback.register(e.getDispatcher(), net.minecraft.commands.Commands.CommandSelection.ALL));
    }

    @Override
    public void onPlayerJoin(Consumer<ServerPlayer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            final Object[] orient$subject4 = new Object[1];
if ((orient$subject4[0] = e.getPlayer()) instanceof ServerPlayer) callback.accept(((ServerPlayer) orient$subject4[0]));
        });
    }

    @Override
    public void onPlayerLeave(Consumer<ServerPlayer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            final Object[] orient$subject5 = new Object[1];
if ((orient$subject5[0] = e.getPlayer()) instanceof ServerPlayer) callback.accept(((ServerPlayer) orient$subject5[0]));
        });
    }

    @Override
    public void onServerStopping(Consumer<MinecraftServer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((FMLServerStoppingEvent e) -> callback.accept(e.getServer()));
    }

    @Override
    public void onServerTick(Consumer<MinecraftServer> callback) {
        Objects.requireNonNull(callback);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) {
                callback.accept(net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer());
            }
        });
    }

    @Override
    public void flammable(Block block, int encouragement, int flammability) {
        if (encouragement < 0 || flammability < 0) throw new IllegalArgumentException("negative fire value");
        Objects.requireNonNull(block);
        // 1.20.1 Forge 中 FireBlock#setFlammable 为私有方法；可燃性由方块覆写 IForgeBlock#getFlammability/getFireSpreadSpeed 控制。
    }
}
