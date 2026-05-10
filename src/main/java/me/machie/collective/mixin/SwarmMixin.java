package me.machie.collective.mixin;

import meteordevelopment.meteorclient.systems.swarm.Swarm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static me.machie.collective.CollectiveAddon.*;

@Mixin(value = Swarm.class, remap = false)
public abstract class SwarmMixin {
    @Inject(method = "postInit", at = @At("HEAD"))
    private static void configureHeadless(CallbackInfo ci) {
        Swarm swarm = Swarm.get();

        if (isWorker) {
            swarm.mode.set(Swarm.Mode.Worker);
            swarm.ip.set(hmc.getConfig().get(SWARM_IP, swarm.ip.get()));
            long port = hmc.getConfig().get(SWARM_PORT, swarm.port.get().longValue());
            swarm.port.set((int) port);
            swarm.autoEnable.set(true);
        }
    }
}
