package org.zhbot.plankmake_overlay;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;
import javax.inject.Inject;

import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Text;

import java.util.Arrays;
import java.util.Set;

@PluginDescriptor(
		name = "Plankmake Overlay",
		description = "A plugin to add an overlay for plankmake"
)
public class PlankmakeOverlayPlugin extends Plugin
{
	private static final Set<Integer> LOG_IDS = ImmutableSet.of(
			ItemID.LOGS,
			ItemID.OAK_LOGS,
			ItemID.TEAK_LOGS,
			ItemID.MAHOGANY_LOGS,
			ItemID.CAMPHOR_LOGS,
			ItemID.IRONWOOD_LOGS,
			ItemID.ROSEWOOD_LOGS
	);

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private PlankmakeOverlayConfig config;

	@Inject
	private PlankmakeOverlayOverlay overlay;

	@Getter
	private boolean magicImbueActive;

	@Getter
	private int[] logSlots = new int[0];

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
	}

	@Provides
	PlankmakeOverlayConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(PlankmakeOverlayConfig.class);
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarbitId() != VarbitID.MAGIC_IMBUE_ACTIVE)
			return;

		magicImbueActive = event.getValue() > 0;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
			return;

		magicImbueActive = client.getVarbitValue(VarbitID.MAGIC_IMBUE_ACTIVE) > 0;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.INV)
			return;

		checkInventoryLogs(event.getItemContainer());
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.preventPlankMakeWithNoLogs())
			return;

		var option = Text.removeTags(client.macroExpand(event.getOption()));
		if (!option.equals("Cast"))
			return;

		var target = Text.removeTags(client.macroExpand(event.getTarget()));
		if (!target.equals("Plank Make"))
			return;

		if (logSlots.length == 0)
			client.getMenu().removeMenuEntry(event.getMenuEntry());
	}

	private void checkInventoryLogs(ItemContainer inv)
	{
		var items = inv.getItems();
		var slots = new int[items.length];
		var count = 0;

		for (var i = 0; i < items.length; i++)
		{
			var item = items[i];
			if (item == null || item.getId() == -1)
				continue;

			if (!LOG_IDS.contains(item.getId()))
				continue;

			var composition = client.getItemDefinition(item.getId());
			if (composition.getNote() != -1)
				continue;

			slots[count++] = i;
		}

		logSlots = Arrays.copyOf(slots, count);
	}
}
