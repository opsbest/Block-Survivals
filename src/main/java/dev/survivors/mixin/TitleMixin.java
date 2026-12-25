package dev.survivors.mixin;

import static dev.survivors.ModLanguage.tr;

import dev.survivors.client.CourtyardMenu;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleMixin extends Screen {
    protected TitleMixin(Component title) { super(title); }

    @Inject(method="init",at=@At("TAIL"))
    private void survivors$menu(CallbackInfo ci) {
        if (minecraft.isDemo()) return;
        addRenderableWidget(Button.builder(Component.literal(tr("§6§lKİRAZ KÖYÜ  §f·  Block Survivors","§6§lCHERRY VILLAGE  §f·  Block Survivors")),
                b->minecraft.setScreen(new CourtyardMenu(this)))
                .bounds(width/2-100,height/4+24,200,20).build());
    }
}
