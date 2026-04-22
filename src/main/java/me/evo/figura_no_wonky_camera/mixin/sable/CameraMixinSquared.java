package me.evo.figura_no_wonky_camera.mixin.sable;

import com.bawnorton.mixinsquared.TargetHandler;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.math.vector.FiguraVec3;
import org.figuramc.figura.utils.RenderUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 1500, remap = false)
public abstract class CameraMixinSquared {

    @Unique private Avatar figuraNoWonkyCamera$avatar;


    @Inject(method = "setup", at = @At(value = "HEAD"))
    private void setupAvatarVar(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        figuraNoWonkyCamera$avatar = AvatarManager.getAvatar(entity);
    }

    @TargetHandler(
            mixin = "dev.ryanhcode.sable.mixin.entity.entity_sublevel_collision.CameraMixin",
            name = "sable$setPosition"
    )
    @ModifyArg(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;call([Ljava/lang/Object;)Ljava/lang/Object;",
                    ordinal = 0
            )
    )
    Object[] asd(Object[] args) {
        double x = (double) args[1];
        double y = (double) args[2];
        double z = (double) args[3];
        if (RenderUtils.vanillaModelAndScript(figuraNoWonkyCamera$avatar)) {

            FiguraVec3 piv = figuraNoWonkyCamera$avatar.luaRuntime.renderer.cameraPivot;
            if (piv != null && piv.notNaN()) {
                x = piv.x;
                y = piv.y;
                z = piv.z;
            }

            FiguraVec3 offset = figuraNoWonkyCamera$avatar.luaRuntime.renderer.cameraOffsetPivot;
            if (offset != null && offset.notNaN()) {
                x += offset.x;
                y += offset.y;
                z += offset.z;
            }
        }
        args[1] = x;
        args[2] = y;
        args[3] = z;
        return args;
    }
}
