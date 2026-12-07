/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.settings.filterlists;

import java.util.ArrayList;
import java.util.List;

import net.wurstclient.settings.filters.*;
import net.wurstclient.util.text.WText;

public final class AutoSwordFilterList extends EntityFilterList
{
	private AutoSwordFilterList(List<EntityFilter> filters)
	{
		super(filters);
	}
	
	public static AutoSwordFilterList create()
	{
		ArrayList<EntityFilter> builder = new ArrayList<>();
		
		builder.add(
			new FilterPlayersSetting(description("filter_players"), false));
		
		builder.add(
			new FilterCreativeSetting(description("filter_creative"), true));
		
		builder.add(
			new FilterSleepingSetting(description("filter_sleeping"), false));
		
		builder.add(new FilterFlyingSetting(description("filter_flying"), 0));
		
		builder.add(
			new FilterHostileSetting(description("filter_hostile"), false));
		
		builder.add(new FilterNeutralSetting(description("filter_neutral"),
			AttackDetectingEntityFilter.Mode.OFF));
		
		builder.add(
			new FilterPassiveSetting(description("filter_passive"), false));
		
		builder.add(new FilterPassiveWaterSetting(
			description("filter_passive_water"), false));
		
		builder
			.add(new FilterBabiesSetting(description("filter_babies"), false));
		
		builder.add(new FilterBatsSetting(description("filter_bats"), false));
		
		builder
			.add(new FilterSlimesSetting(description("filter_slimes"), false));
		
		builder.add(new FilterPetsSetting(description("filter_pets"), false));
		
		builder.add(
			new FilterVillagersSetting(description("filter_villagers"), false));
		
		builder.add(new FilterZombieVillagersSetting(
			description("filter_zombie_villagers"), false));
		
		builder
			.add(new FilterGolemsSetting(description("filter_golems"), false));
		
		builder.add(new FilterPiglinsSetting(description("filter_piglins"),
			AttackDetectingEntityFilter.Mode.OFF));
		
		builder.add(
			new FilterZombiePiglinsSetting(description("filter_zombie_piglins"),
				AttackDetectingEntityFilter.Mode.OFF));
		
		builder.add(new FilterEndermenSetting(description("filter_endermen"),
			AttackDetectingEntityFilter.Mode.OFF));
		
		builder.add(
			new FilterShulkersSetting(description("filter_shulkers"), false));
		
		builder
			.add(new FilterAllaysSetting(description("filter_allays"), false));
		
		builder.add(
			new FilterInvisibleSetting(description("filter_invisible"), false));
		
		builder.add(new FilterNamedSetting(description("filter_named"), false));
		
		builder.add(new FilterProjectilesSetting(
			description("filter_projectiles"), true));
		
		builder.add(new FilterArmorStandsSetting(
			description("filter_armor_stands"), true));
		
		builder.add(
			new FilterCrystalsSetting(description("filter_crystals"), true));
		
		builder.add(new FilterInteractionsSetting(
			description("filter_interactions"), true));
		
		return new AutoSwordFilterList(builder);
	}
	
	private static WText description(String key)
	{
		return WText.translated("description.wurst.setting.autosword." + key);
	}
}
