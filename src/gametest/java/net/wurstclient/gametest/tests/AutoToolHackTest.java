/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.gametest.tests;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.wurstclient.gametest.SingleplayerTest;

public final class AutoToolHackTest extends SingleplayerTest
{
	public AutoToolHackTest(ClientGameTestContext context,
		TestSingleplayerContext spContext)
	{
		super(context, spContext);
	}
	
	/**
	 * Checks that Minecraft still lets AutoTool switch before the first hit,
	 * and that the server uses the new tool for that hit. Which tool AutoTool
	 * prefers is Wurst's own logic and deliberately not tested here.
	 */
	@Override
	protected void runImpl()
	{
		logger.info("Testing AutoTool hack");
		runCommand("gamemode survival");
		runCommand("item replace entity @s hotbar.1 with diamond_hoe");
		context.waitFor(
			mc -> mc.player.getInventory().getItem(1).is(Items.DIAMOND_HOE));
		setBlocksAndWait(blocks -> blocks.set(0, -56, 2, Blocks.MOSS_BLOCK));
		runWurstCommand("t AutoTool on");
		
		// A hoe breaks moss instantly, so there is no second hit
		// that could hide a late switch.
		input.pressKey(options -> options.keyAttack);
		waitFor(mc -> mc.player.getInventory().getItem(1).isDamaged(),
			"AutoTool didn't equip the hoe in time for the first hit");
		
		// Clean up
		runWurstCommand("t AutoTool off");
		context.runOnClient(mc -> mc.player.getInventory().setSelectedSlot(0));
		runCommand("gamemode creative");
		runCommand("kill @e[type=item]");
		clearInventory();
		clearParticles();
		clearToasts();
		clearChat();
		waitForHandSwing();
	}
}
