/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.settings;

import java.util.Locale;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.wurstclient.WurstClient;
import net.wurstclient.util.EntityUtils;
import net.wurstclient.util.text.WText;

public final class AttackRangeModeSetting
	extends EnumSetting<AttackRangeModeSetting.AttackRangeMode>
{
	private static final WText DESCRIPTION = buildDescription();
	
	public AttackRangeModeSetting()
	{
		this(AttackRangeMode.HITBOX);
	}
	
	public AttackRangeModeSetting(AttackRangeMode selected)
	{
		super("Range mode", DESCRIPTION, AttackRangeMode.values(), selected);
	}
	
	public double getDistanceSq(Entity target, Vec3 hitPoint)
	{
		return getSelected().getDistanceSq(target, hitPoint);
	}
	
	private static WText buildDescription()
	{
		WText text = WText
			.translated("description.wurst.setting.generic.attack_range_mode");
		
		for(AttackRangeMode value : AttackRangeMode.values())
			text.append("\n\n\u00a7l" + value.name + "\u00a7r - ")
				.append(value.description);
		
		return text;
	}
	
	public enum AttackRangeMode
	{
		HITBOX("Hitbox"),
		HIT_POINT("Hit point");
		
		private static final String TRANSLATION_KEY_PREFIX =
			"description.wurst.setting.generic.attack_range_mode.";
		
		private final String name;
		private final WText description;
		
		private AttackRangeMode(String name)
		{
			this.name = name;
			description = WText.translated(
				TRANSLATION_KEY_PREFIX + name().toLowerCase(Locale.ROOT));
		}
		
		public double getDistanceSq(Entity target, Vec3 hitPoint)
		{
			return switch(this)
			{
				case HITBOX -> EntityUtils.distanceToHitboxSq(target);
				
				case HIT_POINT -> WurstClient.MC.player.getEyePosition()
					.distanceToSqr(hitPoint);
			};
		}
		
		@Override
		public String toString()
		{
			return name;
		}
	}
}
