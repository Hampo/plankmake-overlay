package org.zhbot.plankmake_overlay;

import net.runelite.client.config.*;

import java.awt.*;

@ConfigGroup(PlankmakeOverlayConfig.group)
public interface PlankmakeOverlayConfig extends Config
{
	String group = "plankmake-overlay";

	@Alpha
	@ConfigItem(
			keyName = "magicImbueColour",
			name = "Magic Imbue Colour",
			description = "The overlay for magic imbue",
			position = 0
	)
	default Color magicImbueColour()
	{
		return new Color(0, 255, 255, 50);
	}

	@Alpha
	@ConfigItem(
			keyName = "plankmakeColour",
			name = "Plankmake Colour",
			description = "The overlay for plankmake",
			position = 1
	)
	default Color plankmakeColour()
	{
		return new Color(0, 255, 0, 50);
	}

	@Alpha
	@ConfigItem(
			keyName = "logColour",
			name = "Log Colour",
			description = "The overlay for the log when no intersection with plankmake",
			position = 2
	)
	default Color logColour()
	{
		return new Color(255, 115, 0, 50);
	}

	@ConfigItem(
			keyName = "preventPlankMakeWithNoLogs",
			name = "Prevent Plank Make With No Logs",
			description = "Removes the \"Cast\" option on the plankmake spell when you have no logs in inventory.",
			position = 3
	)
	default boolean preventPlankMakeWithNoLogs()
	{
		return true;
	}
}
