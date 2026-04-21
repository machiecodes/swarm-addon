package me.machie.collective;

import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class CollectiveAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("Collective");
    public static final HudGroup HUD_GROUP = new HudGroup("Collective");

    @Override
    public void onInitialize() {
        LOG.info("Initializing...");
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "me.machie.collective";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("machiecodes", "collective");
    }
}
