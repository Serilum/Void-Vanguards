package com.serilum.voidvanguards.cmd;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.serilum.collective.functions.MessageFunctions;
import com.serilum.collective.functions.StringFunctions;
import com.serilum.collective.implementations.networking.api.Dispatcher;
import com.serilum.voidvanguards.data.HeadData;
import com.serilum.voidvanguards.data.ServerSaveData;
import com.serilum.voidvanguards.networking.packets.ToClientResetSkyShipPacket;
import com.serilum.voidvanguards.parts.cosmos.functions.CosmosDimensionFunctions;
import com.serilum.voidvanguards.parts.vanguard.functions.VanguardFunctions;
import com.serilum.voidvanguards.parts.voidborn.functions.VoidbornFunctions;
import com.serilum.voidvanguards.util.Reference;
import com.serilum.voidvanguards.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CommandVoidVanguards {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal(Reference.MOD_ID).requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
			.then(Commands.literal("reset")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				ServerPlayer serverPlayer;
				try {
					serverPlayer = source.getPlayerOrException();
				}
				catch (CommandSyntaxException ex) {
					MessageFunctions.sendTranslatableMessage(source, "collective.shared.message.playeronly", ChatFormatting.RED);
					return 1;
				}

				Dispatcher.sendToClient(new ToClientResetSkyShipPacket(), serverPlayer);
				return 1;
			}))

			.then(Commands.literal("return")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				ServerPlayer serverPlayer = source.getPlayer();
				if (!Util.isInCosmosDimension(serverPlayer)) {
					MessageFunctions.sendMessage(source, Component.translatable("collective.voidvanguards.message.cosmosdimension").withStyle(ChatFormatting.RED));
					return 1;
				}

				UUID playerUUID = serverPlayer.getUUID();

				if (!ServerSaveData.get().originalPlayerPositions.containsKey(playerUUID)) {
					MessageFunctions.sendMessage(source, Component.translatable("collective.voidvanguards.message.originallocationsave").withStyle(ChatFormatting.RED));
					return 1;
				}

				if (Util.teleportPlayerToOriginalPosition(serverPlayer)) {
					MessageFunctions.sendMessage(source, Component.translatable("collective.voidvanguards.message.returnedoriginallocation").withStyle(ChatFormatting.DARK_GREEN));
				}
				else {
					MessageFunctions.sendMessage(source, Component.translatable("collective.voidvanguards.message.unablereturnplayer").withStyle(ChatFormatting.RED));
				}

				return 1;
			}))

			.then(Commands.literal("radio")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				VanguardFunctions.generateRadioAtPlayerPosition(source.getPlayer());
				return 1;
			}))

			.then(Commands.literal("generate")
			.then(Commands.literal("cosmos_gate")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				ServerPlayer serverPlayer = source.getPlayer();

				VoidbornFunctions.generateVoidbornCosmosGate(serverPlayer.level(), serverPlayer, serverPlayer.blockPosition().offset(5, 0, 5));

				MessageFunctions.sendTranslatableMessage(serverPlayer, "collective.voidvanguards.message.generatedcosmosgate", ChatFormatting.DARK_GREEN);
				return 1;
			})))

			.then(Commands.literal("teleport")
			.then(Commands.literal("voidborn_base")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				ServerPlayer serverPlayer = source.getPlayer();

				CosmosDimensionFunctions.teleportPlayerToVoidbornBase(serverPlayer.level(), serverPlayer);

				MessageFunctions.sendTranslatableMessage(serverPlayer, "collective.voidvanguards.message.teleportedvoidbornbase", ChatFormatting.DARK_GREEN);
				return 1;
			})))

			.then(Commands.literal("tag")
			.then(Commands.literal("remove")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				ServerPlayer serverPlayer = source.getPlayer();
				for (String tag : serverPlayer.entityTags()) {
					if (tag.toLowerCase().startsWith(Reference.MOD_ID)) {
						Util.removeTag(serverPlayer, tag);
					}
				}

				MessageFunctions.sendTranslatableMessage(serverPlayer, "collective.voidvanguards.message.removedtags", ChatFormatting.DARK_GREEN, Reference.NAME);
				return 1;
			})))

			.then(Commands.literal("head")
			.then(Commands.literal("list")
			.executes((command) -> {
				CommandSourceStack source = command.getSource();

				MessageFunctions.sendTranslatableMessage(source, "collective.voidvanguards.message.generatefollowingheads", ChatFormatting.DARK_GREEN);
				MessageFunctions.sendTranslatableMessage(source, " ", "collective.voidvanguards.message.usageheadname", ChatFormatting.DARK_GREEN, Reference.MOD_ID);

				List<String> headNames = HeadData.getHeadNames();
				Collections.sort(headNames);
				String mnstr = String.join(", ", headNames);
				MessageFunctions.sendMessage(source, mnstr, ChatFormatting.YELLOW);

				return 1;
			})))
			.then(Commands.literal("head")
			.then(Commands.argument("head-name", StringArgument.string()).suggests(headStackSuggestions)
			.executes((command) -> {
				return headCommand(command, 1);
			})))
			.then(Commands.literal("head")
			.then(Commands.argument("head-name", StringArgument.string()).suggests(headStackSuggestions)
			.then(Commands.argument("amount", IntegerArgument.integer(1, 64))
			.executes((command) -> {
				return headCommand(command, IntegerArgument.getInteger(command, "amount"));
			}))))
		);
	}

	private static int headCommand(CommandContext<CommandSourceStack> command, int amount) {
		CommandSourceStack source = command.getSource();
		String headName = StringArgument.getString(command, "head-name").toLowerCase();

		if (!HeadData.getHeadNames().contains(headName)) {
			MessageFunctions.sendTranslatableMessage(source, "collective.voidvanguards.message.headnameexistget", ChatFormatting.RED, headName);
			MessageFunctions.sendTranslatableMessage(source, " ", "collective.voidvanguards.message.usageheadlist", ChatFormatting.RED, Reference.MOD_ID);
			return 1;
		}

		Player player;
		try {
			player = source.getPlayerOrException();
		}
		catch (CommandSyntaxException ex) {
			MessageFunctions.sendTranslatableMessage(source, "collective.shared.message.playeronly", ChatFormatting.RED);
			return 1;
		}

		ItemStack headstack = HeadData.getGeneratedHead(headName);
		headstack.setCount(amount);
		if (!player.getInventory().add(headstack)) {
			player.drop(headstack, false, Prediction.PREDICTED);
		}

		String s = "";
		if (amount > 1) {
			s = "s";
		}

		MessageFunctions.sendTranslatableMessage(source, "collective.shared.message.successfullygeneratedhead", ChatFormatting.DARK_GREEN, amount, StringFunctions.capitalizeFirst(headName.replace("_", " ")));
		return 1;
	}

	public static final SuggestionProvider<CommandSourceStack> headStackSuggestions = SuggestionProviders.serverOnly((server, context, builder) -> SuggestionContext.suggest(
		HeadData.getHeadNames(), builder,
		value -> value,
		value -> Component.literal(value)
	));
}
