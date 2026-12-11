package com.serilum.voidvanguards;

import com.serilum.collective.functions.CreativeModeTabFunctions;
import com.serilum.collective.globalcallbacks.CollectiveGuiCallback;
import com.serilum.collective.services.Services;
import com.serilum.voidvanguards.config.ConfigHandler;
import com.serilum.voidvanguards.events.VoidClientEvents;
import com.serilum.voidvanguards.networking.PacketRegistration;
import com.serilum.voidvanguards.registry.block.CosmosPortalBlock;
import com.serilum.voidvanguards.registry.item.OrbitalRadioItem;
import com.serilum.voidvanguards.registry.item.OrbitalTransponderItem;
import com.serilum.voidvanguards.registry.objects.VanguardBlocks;
import com.serilum.voidvanguards.registry.objects.VanguardItems;
import com.serilum.voidvanguards.util.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.List;

public class ModCommon {

	public static void init() {
		ConfigHandler.initConfig();

		registerPackets();

		load();
	}

	private static void load() {
		if (Services.MODLOADER.isClientSide()) {
			CollectiveGuiCallback.ON_GUI_RENDER.register(((guiGraphics, deltaTracker) -> {
				VoidClientEvents.renderOverlay(guiGraphics, deltaTracker);
			}));
		}
	}

	public static void registerPackets() {
		new PacketRegistration().init();
	}

	public static void registerAssets(Object modEventBusObject) {
		Services.REGISTERBLOCK.registerBlockWithoutItem(
				modEventBusObject,
				Identifier.fromNamespaceAndPath(Reference.MOD_ID, "cosmos_portal"),
				(properties) -> new CosmosPortalBlock(properties),
				BlockBehaviour.Properties.of().noCollision().randomTicks().strength(-1.0F).sound(BlockSoundSets.GLASS).lightLevel(($$0x) -> 11).pushReaction(PushReaction.IMMOVEABLE).mapColor(MapColor.COLOR_CYAN),
				true
		);

		Services.REGISTERITEM.registerItem(
				modEventBusObject,
				Identifier.fromNamespaceAndPath(Reference.MOD_ID, "orbital_radio"),
				(properties) -> new OrbitalRadioItem(properties),
				new Item.Properties()
						.component(DataComponents.CUSTOM_NAME,
								Component.translatable("item.voidvanguards.orbital_radio")
										.withStyle(style -> style.withItalic(false).withColor(0x55FFFF)))
						.component(DataComponents.LORE, new ItemLore(List.of(
								Component.translatable("item.voidvanguards.orbital_radio.lore")
										.withStyle(style -> style.withColor(0xAAAAAA).withItalic(true)),
								Component.translatable("item.voidvanguards.orbital_radio.description")
										.withStyle(style -> style.withColor(0x00FFFF).withItalic(false))
						))),
				CreativeModeTabFunctions.getCreativeModeTabResourceKey("tools_and_utilities"),
				false
		);

		Services.REGISTERITEM.registerItem(
				modEventBusObject,
				Identifier.fromNamespaceAndPath(Reference.MOD_ID, "orbital_transponder"),
				(properties) -> new OrbitalTransponderItem(properties),
				new Item.Properties()
						.component(DataComponents.CUSTOM_NAME,
								Component.translatable("item.voidvanguards.orbital_transponder")
										.withStyle(style -> style.withItalic(false).withColor(0x55FFFF)))
						.component(DataComponents.LORE, new ItemLore(List.of(
								Component.translatable("item.voidvanguards.orbital_transponder.lore")
										.withStyle(style -> style.withColor(0xAAAAAA).withItalic(true)),
								Component.translatable("item.voidvanguards.orbital_transponder.description")
										.withStyle(style -> style.withColor(0x00FFFF).withItalic(false))
						))),
				CreativeModeTabFunctions.getCreativeModeTabResourceKey("tools_and_utilities"),
				true
		);
	}

	public static void setAssets() {
		VanguardItems.ORBITAL_RADIO = (OrbitalRadioItem)Services.REGISTERITEM.getRegisteredItem(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "orbital_radio"));
		VanguardItems.ORBITAL_TRANSPONDER = (OrbitalTransponderItem)Services.REGISTERITEM.getRegisteredItem(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "orbital_transponder"));

		VanguardBlocks.COSMOS_PORTAL = (CosmosPortalBlock)Services.REGISTERBLOCK.getRegisteredBlockWithoutItem(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "cosmos_portal"));
	}
}