/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.settings;

public final class AttackSpeedRandomizationSetting extends SliderSetting
{
	public AttackSpeedRandomizationSetting()
	{
		super("Speed randomization",
			"description.wurst.setting.generic.attack_speed_randomization", 100,
			0, 1000, 50, ValueDisplay.INTEGER.withPrefix("\u00b1")
				.withSuffix("ms").withLabel(0, "off"));
	}
}
