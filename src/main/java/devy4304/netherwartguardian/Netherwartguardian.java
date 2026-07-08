package devy4304.netherwartguardian;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.minecraft.world.InteractionResult;

// Settings Libraries
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

public class Netherwartguardian implements ModInitializer {
	public static final String MOD_ID = "netherwartguardian";

	public static ConfigData config = new ConfigData();

	private static final File CONFIG_FILE = FabricLoader.getInstance()
			.getConfigDir()
			.resolve("netherwartguardian.json")
			.toFile();

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	@Override
	public void onInitialize() {
		loadConfig();

		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
			// 1. Bypass check if creative, spectator, or mod is disabled
			if ((player.isCreative() && config.creativeModeExclusion) || player.isSpectator() || !config.modEnabled) {
				return InteractionResult.PASS;
			}

			BlockState state = world.getBlockState(pos);

			boolean isBypassing = player.isCrouching() && config.crouchEnabled;

			// 2. Nether Wart Protection
			if (state.is(Blocks.NETHER_WART) && config.protectNetherWart) {
				int age = state.getValue(NetherWartBlock.AGE);
				if (age < 3 && !isBypassing) {
					return InteractionResult.FAIL;
				}
			}

			// 3. Standard Crops (Wheat, Carrots, Potatoes, Beetroots)
			if (state.getBlock() instanceof CropBlock crop) {
				// 1. Use our helper method below to get the property safely
				var ageProperty = getSafeAgeProperty(state.getBlock());

				int age = state.getValue(ageProperty);
				int maxAge = crop.getMaxAge(); // Yields 3 for beetroots and 7 for the others!

				if (age < maxAge) {
					if ((state.is(Blocks.WHEAT) && config.protectWheat) ||
							(state.is(Blocks.CARROTS) && config.protectCarrots) ||
							(state.is(Blocks.POTATOES) && config.protectPotatoes) ||
							(state.is(Blocks.BEETROOTS) && config.protectBeetroots)) {

						if (!isBypassing) {
							return InteractionResult.FAIL;
						}
					}
				}
			}

			// 4. Sweet Berry Bush Protection
			if (state.is(Blocks.SWEET_BERRY_BUSH) && config.protectSweetBerryBush) {
				int age = state.getValue(SweetBerryBushBlock.AGE);
				if (age < 3 && !isBypassing) {
					return InteractionResult.FAIL;
				}
			}

			return InteractionResult.PASS;
		});
	}

	public static void saveConfig() {
		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(config, writer);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void loadConfig() {
		if (CONFIG_FILE.exists()) {
			try (FileReader reader = new FileReader(CONFIG_FILE)) {
				config = GSON.fromJson(reader, ConfigData.class);
			} catch (IOException e) {
				e.printStackTrace();
			}
		} else {
			saveConfig(); // Creates the default file if it doesn't exist yet
		}
	}

	public static class ConfigData {
		public boolean modEnabled = true;
		public boolean crouchEnabled = true;
		public boolean creativeModeExclusion = true;

		public boolean protectNetherWart = true;
		public boolean protectWheat = false;
		public boolean protectBeetroots = false;
		public boolean protectCarrots = false;
		public boolean protectPotatoes = false;
		public boolean protectSweetBerryBush = false;
	}

	// Helper method to safely return the correct public age property based on the block type
	private static net.minecraft.world.level.block.state.properties.IntegerProperty getSafeAgeProperty(net.minecraft.world.level.block.Block block) {
		if (block == Blocks.BEETROOTS) {
			return BlockStateProperties.AGE_3;
		}
		return BlockStateProperties.AGE_7; // Handles Wheat, Carrots, and Potatoes perfectly!
	}
}