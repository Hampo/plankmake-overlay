package org.zhbot.plankmake_overlay;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
		name = "Plankmake Overlay",
		description = "A plugin to add an overlay for plankmake"
)
public class PlankmakeOverlayPlugin extends Plugin
{
	@Inject
	private EventBus eventBus;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private PlankmakeOverlayOverlay overlay;

	@Override
	protected void startUp() throws Exception
	{
		eventBus.register(overlay);
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		eventBus.unregister(overlay);
	}

	@Provides
	PlankmakeOverlayConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PlankmakeOverlayConfig.class);
	}
}
