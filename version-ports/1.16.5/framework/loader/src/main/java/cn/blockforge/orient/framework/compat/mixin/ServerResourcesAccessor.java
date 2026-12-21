// 作者：mryt233
package cn.blockforge.orient.framework.compat.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftServer.class)
public interface ServerResourcesAccessor {
    @Accessor("resources") ServerResources orient$getServerResources();
}
