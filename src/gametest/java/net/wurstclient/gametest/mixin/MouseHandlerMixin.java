/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.gametest.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.minecraft.client.MouseHandler;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin
{
	/**
	 * Stops Minecraft from replacing the test's cursor position with the real
	 * one whenever a screen opens or the window resizes. The Client GameTest
	 * API blocks mouse events, but not this, so the real cursor could
	 * otherwise hover over things in test screenshots.
	 */
	@WrapWithCondition(method = "resyncMousePosition",
		at = {
			@At(value = "FIELD",
				target = "Lnet/minecraft/client/MouseHandler;xpos:D",
				opcode = Opcodes.PUTFIELD),
			@At(value = "FIELD",
				target = "Lnet/minecraft/client/MouseHandler;ypos:D",
				opcode = Opcodes.PUTFIELD)})
	private boolean shouldUseRealCursorPos(MouseHandler mouseHandler,
		double realPos)
	{
		return false;
	}
}
