package org.zhbot.plankmake_overlay;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class PlankmakeOverlayPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(PlankmakeOverlayPlugin.class);
		RuneLite.main(args);
	}
}