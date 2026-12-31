package wild.visuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wild.visuals.Emotes;

@Mixin(BipedEntityModel.class)
public class PoseMixin {
    @Inject(method = "setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V", at = @At("TAIL"))
    private void wild$pose(BipedEntityRenderState state, CallbackInfo ci) {
        var me = MinecraftClient.getInstance().player;
        if (Emotes.active >= 0 && me != null && state instanceof PlayerEntityRenderState p && p.id == me.getId())
            Emotes.pose((BipedEntityModel<?>) (Object) this);
    }
}
