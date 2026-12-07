/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.gametest.mixin;

import java.util.Comparator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.Monitor;
import com.mojang.blaze3d.platform.MonitorManager;
import com.mojang.blaze3d.platform.Window;

@Mixin(Window.class)
public abstract class WindowMixin
{
	/**
	 * Opens the test window on a secondary monitor if one exists, so that
	 * it's less in the way. Purely for convenience.
	 */
	@WrapOperation(method = "<init>*",
		at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/platform/MonitorManager;getMonitor(J)Lcom/mojang/blaze3d/platform/Monitor;"),
		require = 0)
	private Monitor useSecondaryMonitor(MonitorManager manager,
		long primaryHandle, Operation<Monitor> original)
	{
		return manager.monitors.values().stream()
			.filter(monitor -> monitor.monitor() != primaryHandle)
			.max(Comparator.comparingInt(Monitor::x))
			.orElseGet(() -> original.call(manager, primaryHandle));
	}
}
