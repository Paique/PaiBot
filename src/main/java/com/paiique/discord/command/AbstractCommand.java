package com.paiique.discord.command;

import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.DiscordLocale;
import net.dv8tion.jda.api.interactions.IntegrationType;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import net.dv8tion.jda.api.interactions.commands.build.*;
import net.dv8tion.jda.api.interactions.commands.localization.LocalizationFunction;
import net.dv8tion.jda.api.interactions.commands.localization.LocalizationMap;
import net.dv8tion.jda.api.utils.data.DataObject;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public abstract class AbstractCommand implements SlashCommandData {
    protected final SlashCommandData internalData;

    public AbstractCommand(String name, String description) {
        this.internalData = Commands.slash(name, description);
    }

    public abstract void execute(SlashCommandInteraction interaction, MessageChannelUnion channel);

    @NotNull
    @Override
    public DataObject toData() {
        return internalData.toData();
    }

    @NotNull
    @Override
    public Command.Type getType() {
        return internalData.getType();
    }

    @NotNull
    @Override
    public String getName() {
        return internalData.getName();
    }

    @NotNull
    @Override
    public String getDescription() {
        return internalData.getDescription();
    }

    @NotNull
    @Override
    public SlashCommandData setNSFW(boolean nsfw) {
        internalData.setNSFW(nsfw);
        return this;
    }

    @NotNull
    @Override
    public SlashCommandData setDefaultPermissions(@NotNull DefaultMemberPermissions permission) {
        internalData.setDefaultPermissions(permission);
        return this;
    }

    @Nonnull
    @Override
    public SlashCommandData setLocalizationFunction(@NotNull LocalizationFunction localizationFunction) {
        return internalData.setLocalizationFunction(localizationFunction);
    }

    @Nonnull
    @Override
    public SlashCommandData setName(@NotNull String name) {
        return internalData.setName(name);
    }

    @Nonnull
    @Override
    public SlashCommandData setNameLocalization(@NotNull DiscordLocale locale, @NotNull String name) {
        return internalData.setNameLocalization(locale, name);
    }

    @Nonnull
    @Override
    public SlashCommandData setNameLocalizations(@NotNull Map<DiscordLocale, String> map) {
        return internalData.setNameLocalizations(map);
    }

    @Nonnull
    @Override
    public SlashCommandData setContexts(@NotNull InteractionContextType... contexts) {
        return internalData.setContexts(contexts);
    }

    @Nonnull
    @Override
    public SlashCommandData setContexts(@NotNull Collection<InteractionContextType> contexts) {
        return internalData.setContexts(contexts);
    }

    @Nonnull
    @Override
    public SlashCommandData setIntegrationTypes(@NotNull IntegrationType... integrationTypes) {
        return internalData.setIntegrationTypes(integrationTypes);
    }

    @Nonnull
    @Override
    public SlashCommandData setIntegrationTypes(@NotNull Collection<IntegrationType> integrationTypes) {
        return internalData.setIntegrationTypes(integrationTypes);
    }

    @Nonnull
    @Override
    public SlashCommandData setDescription(@NotNull String description) {
        return internalData.setDescription(description);
    }

    @Nonnull
    @Override
    public SlashCommandData setDescriptionLocalization(@NotNull DiscordLocale locale, @NotNull String description) {
        return internalData.setDescriptionLocalization(locale, description);
    }

    @Nonnull
    @Override
    public SlashCommandData setDescriptionLocalizations(@NotNull Map<DiscordLocale, String> map) {
        return internalData.setDescriptionLocalizations(map);
    }

    @Nonnull
    @Override
    public LocalizationMap getDescriptionLocalizations() {
        return internalData.getDescriptionLocalizations();
    }

    @Override
    public boolean removeOptions(@NotNull Predicate<? super OptionData> condition) {
        return internalData.removeOptions(condition);
    }

    @Override
    public boolean removeOptionByName(@NotNull String name) {
        return internalData.removeOptionByName(name);
    }

    @Override
    public boolean removeSubcommands(@NotNull Predicate<? super SubcommandData> condition) {
        return internalData.removeSubcommands(condition);
    }

    @Override
    public boolean removeSubcommandByName(@NotNull String name) {
        return internalData.removeSubcommandByName(name);
    }

    @Override
    public boolean removeSubcommandGroups(@NotNull Predicate<? super SubcommandGroupData> condition) {
        return internalData.removeSubcommandGroups(condition);
    }

    @Override
    public boolean removeSubcommandGroupByName(@NotNull String name) {
        return internalData.removeSubcommandGroupByName(name);
    }

    @Nonnull
    @Override
    public List<SubcommandData> getSubcommands() {
        return internalData.getSubcommands();
    }

    @Nonnull
    @Override
    public List<SubcommandGroupData> getSubcommandGroups() {
        return internalData.getSubcommandGroups();
    }

    @Nonnull
    @Override
    public List<OptionData> getOptions() {
        return internalData.getOptions();
    }

    @Nonnull
    @Override
    public SlashCommandData addOptions(@NotNull OptionData... options) {
        return internalData.addOptions(options);
    }

    @Nonnull
    @Override
    public SlashCommandData addOptions(@NotNull Collection<? extends OptionData> options) {
        return internalData.addOptions(options);
    }

    @Nonnull
    @Override
    public SlashCommandData addOption(@NotNull OptionType type, @NotNull String name, @NotNull String description, boolean required, boolean autoComplete) {
        return internalData.addOption(type, name, description, required, autoComplete);
    }

    @Nonnull
    @Override
    public SlashCommandData addOption(@NotNull OptionType type, @NotNull String name, @NotNull String description, boolean required) {
        return internalData.addOption(type, name, description, required);
    }

    @Nonnull
    @Override
    public SlashCommandData addOption(@NotNull OptionType type, @NotNull String name, @NotNull String description) {
        return internalData.addOption(type, name, description);
    }

    @Nonnull
    @Override
    public SlashCommandData addSubcommands(@NotNull SubcommandData... subcommands) {
        return internalData.addSubcommands(subcommands);
    }

    @Nonnull
    @Override
    public SlashCommandData addSubcommands(@NotNull Collection<? extends SubcommandData> subcommands) {
        return internalData.addSubcommands(subcommands);
    }

    @Nonnull
    @Override
    public SlashCommandData addSubcommandGroups(@NotNull SubcommandGroupData... groups) {
        return internalData.addSubcommandGroups(groups);
    }

    @Nonnull
    @Override
    public SlashCommandData addSubcommandGroups(@NotNull Collection<? extends SubcommandGroupData> groups) {
        return internalData.addSubcommandGroups(groups);
    }

    @Nonnull
    public static SlashCommandData fromCommand(@NotNull Command command) {
        return SlashCommandData.fromCommand(command);
    }

    @Nonnull
    public static SlashCommandData fromData(@NotNull DataObject object) {
        return SlashCommandData.fromData(object);
    }

    @Nonnull
    @Override
    public LocalizationMap getNameLocalizations() {
        return internalData.getNameLocalizations();
    }

    @Nonnull
    @Override
    public DefaultMemberPermissions getDefaultPermissions() {
        return internalData.getDefaultPermissions();
    }

    @Nonnull
    @Override
    public Set<InteractionContextType> getContexts() {
        return internalData.getContexts();
    }

    @Nonnull
    @Override
    public Set<IntegrationType> getIntegrationTypes() {
        return internalData.getIntegrationTypes();
    }

    @Override
    public boolean isNSFW() {
        return internalData.isNSFW();
    }
}
