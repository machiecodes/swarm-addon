package me.machie.collective.specifics;

import me.earth.headlessmc.api.HeadlessMc;
import me.earth.headlessmc.api.command.AbstractCommand;
import me.earth.headlessmc.api.command.CommandUtil;
import net.minecraft.client.Minecraft;

public class StopCommand extends AbstractCommand {
    public StopCommand(HeadlessMc ctx) {
        super(ctx, "stop", "Stops Minecraft without exiting HMC.");
    }

    @Override
    public void execute(String line, String... args) {
        if (CommandUtil.hasFlag("-force", args)) {
            ctx.log("Forcing Minecraft to exit!");
            System.exit(0);
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ctx.log("Stopping Minecraft...");
        mc.execute(mc::stop);
    }

    @Override
    public boolean matches(String line, String... args) {
        if (args.length > 0) {
            String lower = args[0].toLowerCase();
            return lower.equals("stop") || lower.equals("quit") || lower.equals("exit");
        }

        return false;
    }
}
