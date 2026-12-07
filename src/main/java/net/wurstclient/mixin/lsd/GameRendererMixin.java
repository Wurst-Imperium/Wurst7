/*
 * Copyright (c) 2014-2026 Wurst-Imperium and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package net.wurstclient.mixin.lsd;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.wurstclient.WurstClient;
import net.wurstclient.hacks.LsdHack;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin
{
	@Shadow
	@Final
	private Minecraft minecraft;
	
	@Shadow
	@Final
	private RenderTarget mainRenderTarget;
	
	@Shadow
	@Final
	private CrossFrameResourcePool resourcePool;
	
	/**
	 * Applies the LSD post-effect after vanilla's post-effect, so that it
	 * stacks on top of spectated entity effects instead of replacing them.
	 */
	@Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V",
		at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V",
			ordinal = 0),
		slice = @Slice(from = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V")))
	private void onRenderPostEffects(DeltaTracker deltaTracker,
		boolean advanceGameTime, CallbackInfo ci)
	{
		if(!WurstClient.INSTANCE.getHax().lsdHack.isEnabled())
			return;
		
		PostChain postChain = minecraft.getShaderManager().getPostChain(
			LsdHack.LSD_POST_EFFECT, LevelTargetBundle.MAIN_TARGETS);
		if(postChain != null)
			postChain.process(mainRenderTarget, resourcePool);
	}
}
