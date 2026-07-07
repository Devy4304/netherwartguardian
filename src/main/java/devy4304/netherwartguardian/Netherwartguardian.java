package devy4304.netherwartguardian;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;

// Modern Mojang Mappings paths:
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.InteractionResult; // ActionResult is now InteractionResult!

public class Netherwartguardian implements ModInitializer {
	public static final String MOD_ID = "netherwartguardian";

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.

		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
			// 1. Bypass the check if the player is in creative or spectator mode
			if (player.isCreative() || player.isSpectator()) {
				return InteractionResult.PASS;
			}

			BlockState state = world.getBlockState(pos);

			// 2. Check if the player is left-clicking Nether Wart
			if (state.is(Blocks.NETHER_WART)) {
				int age = state.getValue(NetherWartBlock.AGE);

				// 3. Age 3 is fully grown. If it's less than 3, and they aren't crouching, cancel it!
				if (age < 3 && !player.isCrouching()) {
					return InteractionResult.FAIL; // Stops the block-breaking process
				}
			}

			return InteractionResult.PASS;
		});
	}
}