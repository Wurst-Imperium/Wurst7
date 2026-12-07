/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.settings;

import net.wurstclient.util.Rotation;
import net.wurstclient.util.RotationUtils;

public final class WaitForRotPacketSetting extends CheckboxSetting
{
	public WaitForRotPacketSetting()
	{
		this(false);
	}
	
	public WaitForRotPacketSetting(boolean checked)
	{
		super("Wait for rotation packet",
			"description.wurst.setting.generic.wait_for_rot_packet", checked);
	}
	
	public Rotation getRotation()
	{
		return isChecked() ? RotationUtils.getLastReportedRotation()
			: RotationUtils.getClientRotation();
	}
}
