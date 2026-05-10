package me.machie.collective;

import com.mojang.logging.LogUtils;
import me.earth.headlessmc.api.HeadlessMc;
import me.earth.headlessmc.api.HeadlessMcApi;
import me.earth.headlessmc.api.command.Command;
import me.earth.headlessmc.api.command.CommandContext;
import me.earth.headlessmc.api.command.CopyContext;
import me.earth.headlessmc.api.config.Property;
import me.earth.headlessmc.api.config.PropertyTypes;
import me.earth.headlessmc.mc.commands.MinecraftContext;
import me.machie.collective.specifics.MeteorCommand;
import me.machie.collective.specifics.StopCommand;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.swarm.Swarm;
import meteordevelopment.meteorclient.utils.PostInit;
import org.slf4j.Logger;

public class CollectiveAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    private final Property<Boolean> SWARM_WORKER = PropertyTypes.bool("swarm.worker");
    public static final Property<String> SWARM_IP = PropertyTypes.string("swarm.ip");
    public static final Property<Long> SWARM_PORT = PropertyTypes.number("swarm.port");

    public static HeadlessMc hmc;
    public static boolean isWorker;
    public static String ip;
    public static long port;

    @Override
    public void onInitialize() {
        LOG.info("Initializing...");
        long startTime = System.currentTimeMillis();

        hmc = HeadlessMcApi.getInstance();

        if (hmc == null) {
            LOG.warn("Could not find HeadlessMC instance.");
        } else {
            addCommands();
        }

        isWorker = hmc != null && hmc.getConfig().get(SWARM_WORKER, false);

        if (isWorker) {
            LOG.warn("Property swarm.worker is true, will initialize as worker.");
        } else {
            LOG.warn("Property swarm.worker is false or missing, will initialize as host.");
        }


        LOG.info("Initialized in {}ms.", System.currentTimeMillis() - startTime);
    }

    private void addCommands() {
        CommandContext context = hmc.getCommandLine().getBaseContext();

        for (Command command : context) {
            if (command instanceof MeteorCommand) {
                LOG.info("Commands added by another Meteor instance.");
                break;
            }
        }

        if (context instanceof MinecraftContext minecraftContext) {
            minecraftContext.add(new MeteorCommand(hmc));
            minecraftContext.add(new StopCommand(hmc));
        } else {
            CopyContext commands = new CopyContext(hmc, true);

            commands.add(new MeteorCommand(hmc));
            commands.add(new StopCommand(hmc));

            hmc.getCommandLine().setBaseContext(commands);
            hmc.getCommandLine().setCommandContext(commands);
        }
    }

    @Override
    public String getPackage() {
        return "me.machie.collective";
    }
}
