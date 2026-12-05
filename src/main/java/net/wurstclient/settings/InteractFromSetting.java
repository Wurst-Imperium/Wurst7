/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.settings;

import java.util.Locale;

import net.wurstclient.hack.Hack;
import net.wurstclient.util.text.WText;

public final class InteractFromSetting
	extends EnumSetting<InteractFromSetting.InteractFrom>
{
	public InteractFromSetting(Hack hack, InteractFrom selected)
	{
		super("Interact from", buildDescription(hack), InteractFrom.values(),
			selected);
	}
	
	private static WText buildDescription(Hack hack)
	{
		WText text = WText.translated("description.wurst.setting."
			+ hack.getName().toLowerCase(Locale.ROOT) + ".interact_from");
		
		for(InteractFrom value : InteractFrom.values())
			text = text
				.append(WText.literal("\n\n\u00a7l" + value.name + ":\u00a7r "))
				.append(value.description);
		
		return text;
	}
	
	public enum InteractFrom
	{
		CAMERA("Camera"),
		PLAYER("Player");
		
		private static final String TRANSLATION_KEY_PREFIX =
			"description.wurst.setting.generic.interact_from.";
		
		private final String name;
		private final WText description;
		
		private InteractFrom(String name)
		{
			this.name = name;
			description = WText.translated(
				TRANSLATION_KEY_PREFIX + name().toLowerCase(Locale.ROOT));
		}
		
		@Override
		public String toString()
		{
			return name;
		}
	}
}
