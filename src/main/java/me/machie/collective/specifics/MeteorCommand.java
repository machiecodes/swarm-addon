package me.machie.collective.specifics;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.earth.headlessmc.api.HeadlessMc;
import me.earth.headlessmc.api.command.AbstractCommand;
import me.earth.headlessmc.mc.brigadier.BrigadierWrapper;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.Commands;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class MeteorCommand extends AbstractCommand {
    private final AtomicReference<ClientSuggestionProvider> lastProvider = new AtomicReference<>();
    private volatile Set<String> knownCommands;

    public MeteorCommand(HeadlessMc ctx) {
        super(ctx, "meteor", "Execute Meteor commands via the CLI.");
    }

    private Set<String> knownCommands() {
        if (knownCommands == null) {
            knownCommands = Commands.COMMANDS.stream()
                .map(Command::getName)
                .collect(Collectors.toUnmodifiableSet());
        }
        return knownCommands;
    }

    @Override
    public void execute(String line, String... args) {
        String input = line.substring("meteor ".length());
        String commandName = input.split(" ")[0];

        if (!knownCommands().contains(commandName)) {
            ctx.log("Unknown Meteor command: " + commandName);
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            ClientPacketListener connection = mc.getConnection();
            ClientSuggestionProvider provider = connection != null
                ? connection.getSuggestionsProvider()
                : lastProvider.get();

            if (connection != null) {
                lastProvider.set(provider);
            }

            if (provider == null) {
                ctx.log("Cannot execute commands before joining a world for the first time.");
                return;
            }

            try {
                Commands.DISPATCHER.execute(input, provider);
            } catch (CommandSyntaxException e) {
                ctx.log("Bad syntax: " + e.getMessage());
            } catch (Exception e) {
                ctx.log("Command failed: " + e.getMessage());
            }
        });
    }

    @Override
    public void getCompletions(String line, List<Map.Entry<String, String>> completions, String... args) {
        if (!line.toLowerCase(Locale.ENGLISH).startsWith("meteor ")) {
            super.getCompletions(line, completions, args);
            return;
        }

        String unprefixed = line.substring("meteor ".length());

        if (unprefixed.isEmpty()) {
            for (Command command : Commands.COMMANDS) {
                completions.add(new AbstractMap.SimpleEntry<>(command.getName(), command.getDescription()));
            }
            return;
        }

        ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
        if (networkHandler == null) {
            return;
        }

        List<Map.Entry<String, String>> mainThreadCompletions = new ArrayList<>();
        // schedule because we do not want to run into concurrency issues, e.g. when iterating over commands
        CompletableFuture<Void> scheduled = Minecraft.getInstance().submit(() -> {
            CommandDispatcher<ClientSuggestionProvider> dispatcher = Commands.DISPATCHER;
            ClientSuggestionProvider suggestionsProvider = networkHandler.getSuggestionsProvider();
            Collection<String> customTabSuggestions = suggestionsProvider.getCustomTabSuggestions();
            BiFunction<Collection<String>, SuggestionsBuilder, CompletableFuture<Suggestions>> suggestFunction =
                SharedSuggestionProvider::suggest;
            mainThreadCompletions.addAll(BrigadierWrapper.getCompletions(dispatcher, suggestionsProvider,
                customTabSuggestions, suggestFunction, "/" + unprefixed));
        });

        try {
            scheduled.get(1, TimeUnit.SECONDS);
            completions.addAll(mainThreadCompletions);
        } catch (InterruptedException | ExecutionException | TimeoutException ignored) {
            // failed to get completions in time
        }
    }

    @Override
    public boolean matches(String line, String... args) {
        return line.toLowerCase(Locale.ENGLISH).startsWith("meteor");
    }
}
