package me.machie.swarmaddon;

import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class SwarmAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("Swarm Addon");
    public static final HudGroup HUD_GROUP = new HudGroup("Swarm Addon");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Swarm Addon");
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "me.machie.swarm";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("machiecodes", "swarm-addon");
    }
}
