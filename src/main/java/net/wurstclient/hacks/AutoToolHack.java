/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.hacks;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.wurstclient.Category;
import net.wurstclient.SearchTags;
import net.wurstclient.events.BlockBreakingProgressListener;
import net.wurstclient.events.UpdateListener;
import net.wurstclient.hack.Hack;
import net.wurstclient.mixinterface.IMultiPlayerGameMode;
import net.wurstclient.settings.CheckboxSetting;
import net.wurstclient.settings.SliderSetting;
import net.wurstclient.settings.SliderSetting.ValueDisplay;
import net.wurstclient.util.BlockUtils;
import net.wurstclient.util.InventoryUtils;
import net.wurstclient.util.ItemUtils;

@SearchTags({"auto tool", "AutoSwitch", "auto switch"})
public final class AutoToolHack extends Hack
	implements BlockBreakingProgressListener, UpdateListener
{
	private final CheckboxSetting useSwords = new CheckboxSetting("Use swords",
		"Uses swords to break leaves, cobwebs, etc.", false);
	
	private final CheckboxSetting useHands = new CheckboxSetting("Use hands",
		"Uses an empty hand or a non-damageable item when no applicable tool is"
			+ " found.",
		true);
	
	private final SliderSetting repairMode = new SliderSetting("Repair mode",
		"Prevents tools from being used when their durability reaches the given"
			+ " threshold, so you can repair them before they break.\n"
			+ "Can be adjusted from 0 (off) to 100 remaining uses.",
		0, 0, 100, 1, ValueDisplay.INTEGER.withLabel(0, "off"));
	
	private final CheckboxSetting switchBack = new CheckboxSetting(
		"Switch back", "After using a tool, automatically switches back to the"
			+ " previously selected slot.",
		false);
	
	private int originalSlot = -1;
	private int lastToolSlot;
	
	public AutoToolHack()
	{
		super("AutoTool");
		
		setCategory(Category.BLOCKS);
		addSetting(useSwords);
		addSetting(useHands);
		addSetting(repairMode);
		addSetting(switchBack);
	}
	
	@Override
	protected void onEnable()
	{
		WURST.getHax().autoLibrarianHack.setEnabled(false);
		WURST.getHax().treeBotHack.setEnabled(false);
		WURST.getHax().tunnellerHack.setEnabled(false);
		
		EVENTS.add(BlockBreakingProgressListener.class, this);
		EVENTS.add(UpdateListener.class, this);
	}
	
	@Override
	protected void onDisable()
	{
		EVENTS.remove(BlockBreakingProgressListener.class, this);
		EVENTS.remove(UpdateListener.class, this);
		restoreSlot();
	}
	
	@Override
	public void onBlockBreakingProgress(BlockBreakingProgressEvent event)
	{
		BlockPos pos = event.getBlockPos();
		if(!BlockUtils.canBeClicked(pos))
			return;
		
		Inventory inventory = MC.player.getInventory();
		int slotBefore = inventory.getSelectedSlot();
		if(slotBefore != lastToolSlot)
			originalSlot = -1;
		
		equipBestTool(pos, useSwords.isChecked(), useHands.isChecked(),
			repairMode.getValueI());
		
		int slotAfter = inventory.getSelectedSlot();
		if(slotAfter != slotBefore && originalSlot == -1)
			originalSlot = slotBefore;
		
		lastToolSlot = slotAfter;
	}
	
	@Override
	public void onUpdate()
	{
		if(!isMining())
			restoreSlot();
	}
	
	private void restoreSlot()
	{
		if(originalSlot != -1 && switchBack.isChecked() && MC.player != null)
		{
			Inventory inventory = MC.player.getInventory();
			if(inventory.getSelectedSlot() == lastToolSlot)
				inventory.setSelectedSlot(originalSlot);
		}
		
		originalSlot = -1;
	}
	
	private boolean isMining()
	{
		// Keep the tool through instant breaks and the delay between blocks
		return MC.gameMode.isDestroying()
			|| MC.options.keyAttack.isDown() && MC.hitResult != null
				&& MC.hitResult.getType() == HitResult.Type.BLOCK;
	}
	
	public void equipIfEnabled(BlockPos pos)
	{
		if(!isEnabled())
			return;
		
		equipBestTool(pos, useSwords.isChecked(), useHands.isChecked(),
			repairMode.getValueI());
	}
	
	public void equipBestTool(BlockPos pos, boolean useSwords, boolean useHands,
		int repairMode)
	{
		LocalPlayer player = MC.player;
		if(player.getAbilities().instabuild || player.isSpectator()
			|| player.isUsingItem())
			return;
		
		if(BlockUtils.isUnbreakable(pos))
			return;
		
		ItemStack heldItem = player.getMainHandItem();
		boolean heldItemDamageable = isDamageable(heldItem);
		if(heldItemDamageable && isTooDamaged(heldItem, repairMode))
			putAwayDamagedTool(repairMode);
		
		BlockState state = BlockUtils.getState(pos);
		int bestSlot = getBestSlot(state, useSwords, repairMode);
		if(bestSlot == -1)
		{
			if(useHands && heldItemDamageable && isWrongTool(heldItem, state))
				selectFallbackSlot();
			
			return;
		}
		
		player.getInventory().setSelectedSlot(bestSlot);
	}
	
	private int getBestSlot(BlockState state, boolean useSwords, int repairMode)
	{
		LocalPlayer player = MC.player;
		Inventory inventory = player.getInventory();
		ItemStack heldItem = MC.player.getMainHandItem();
		
		float bestSpeed = getMiningSpeed(heldItem, state);
		if(isTooDamaged(heldItem, repairMode))
			bestSpeed = 1;
		int bestSlot = -1;
		
		for(int slot = 0; slot < 9; slot++)
		{
			if(slot == inventory.getSelectedSlot())
				continue;
			
			ItemStack stack = inventory.getItem(slot);
			
			float speed = getMiningSpeed(stack, state);
			if(speed <= bestSpeed)
				continue;
			
			if(!useSwords && stack.is(ItemTags.SWORDS))
				continue;
			
			if(isTooDamaged(stack, repairMode))
				continue;
			
			bestSpeed = speed;
			bestSlot = slot;
		}
		
		return bestSlot;
	}
	
	private float getMiningSpeed(ItemStack stack, BlockState state)
	{
		float speed = stack.getDestroySpeed(state);
		if(speed <= 1)
			return speed;
		
		OptionalDouble efficiency = ItemUtils.calculateModifiedAttribute(stack,
			Attributes.MINING_EFFICIENCY, EquipmentSlot.MAINHAND);
		return speed + (float)efficiency.orElseGet(() -> MC.player
			.getAttributeBaseValue(Attributes.MINING_EFFICIENCY));
	}
	
	private boolean isDamageable(ItemStack stack)
	{
		return !stack.isEmpty() && stack.isDamageableItem();
	}
	
	private boolean isTooDamaged(ItemStack stack, int repairMode)
	{
		return stack.getMaxDamage() - stack.getDamageValue() <= repairMode;
	}
	
	private void putAwayDamagedTool(int repairMode)
	{
		Inventory inv = MC.player.getInventory();
		int selectedSlot = inv.getSelectedSlot();
		IMultiPlayerGameMode gm = IMC.getGameMode();
		
		// If there's an empty slot in the main inventory,
		// shift-click the damaged item out of the hotbar
		OptionalInt emptySlot = IntStream.range(9, 36)
			.filter(i -> !inv.getItem(i).isEmpty()).findFirst();
		if(emptySlot.isPresent())
		{
			gm.windowClick_QUICK_MOVE(
				InventoryUtils.toNetworkSlot(selectedSlot));
			return;
		}
		
		// Failing that, swap with a non-damageable item
		OptionalInt nonDamageableSlot = IntStream.range(9, 36)
			.filter(i -> !isDamageable(inv.getItem(i))).findFirst();
		if(nonDamageableSlot.isPresent())
		{
			gm.windowClick_SWAP(nonDamageableSlot.getAsInt(), selectedSlot);
			return;
		}
		
		// Failing that, swap with a less damaged item
		OptionalInt notTooDamagedSlot = IntStream.range(9, 36)
			.filter(i -> !isTooDamaged(inv.getItem(i), repairMode)).findFirst();
		if(notTooDamagedSlot.isPresent())
		{
			gm.windowClick_SWAP(notTooDamagedSlot.getAsInt(), selectedSlot);
			return;
		}
		
		// Failing all of the above (whole inventory full of damaged tools),
		// just swap with the top-left slot
		gm.windowClick_SWAP(0, selectedSlot);
	}
	
	private boolean isWrongTool(ItemStack heldItem, BlockState state)
	{
		return getMiningSpeed(heldItem, state) <= 1;
	}
	
	private void selectFallbackSlot()
	{
		int fallbackSlot = getFallbackSlot();
		Inventory inventory = MC.player.getInventory();
		
		if(fallbackSlot == -1)
		{
			int prevSlot = inventory.getSelectedSlot();
			if(prevSlot == 8)
				inventory.setSelectedSlot(0);
			else
				inventory.setSelectedSlot(prevSlot + 1);
			
			return;
		}
		
		inventory.setSelectedSlot(fallbackSlot);
	}
	
	private int getFallbackSlot()
	{
		Inventory inventory = MC.player.getInventory();
		
		for(int slot = 0; slot < 9; slot++)
		{
			if(slot == inventory.getSelectedSlot())
				continue;
			
			ItemStack stack = inventory.getItem(slot);
			
			if(!isDamageable(stack))
				return slot;
		}
		
		return -1;
	}
}
