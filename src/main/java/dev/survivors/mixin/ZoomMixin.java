package dev.survivors.mixin;

import dev.survivors.client.SurvivorsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class ZoomMixin {
    @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
    private void survivors$zoom(long handle,double x,double y,CallbackInfo ci) {
        var mc=Minecraft.getInstance();
        if (!SurvivorsClient.active || mc.screen!=null || mc.player==null || mc.player.isShiftKeyDown() || y==0) return;
        SurvivorsClient.zoom(y);
        ci.cancel();
    }
}
