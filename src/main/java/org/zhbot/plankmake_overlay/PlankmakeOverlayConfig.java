package org.zhbot.plankmake_overlay;

import net.runelite.client.config.*;

import java.awt.*;

@ConfigGroup(PlankmakeOverlayConfig.group)
public interface PlankmakeOverlayConfig extends Config
{
	String group = "plankmake-overlay";

	@Alpha
	@ConfigItem(
			keyName = "plankmakeColour",
			name = "Plankmake Colour",
			description = "The overlay for plankmake/log",
			position = 0
	)
	default Color plankmakeColour()
	{
		return new Color(0, 255, 0, 50);
	}

	@Alpha
	@ConfigItem(
			keyName = "magicImbueColour",
			name = "Magic Imbue Colour",
			description = "The overlay for magic imbue",
			position = 1
	)
	default Color magicImbueColour()
	{
		return new Color(0, 255, 255, 50);
	}
}
