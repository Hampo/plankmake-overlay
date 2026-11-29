package org.zhbot.plankmake_overlay;

import com.google.common.collect.ImmutableSet;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

import javax.inject.Inject;
import java.awt.*;
import java.util.Arrays;
import java.util.Set;

public class PlankmakeOverlayOverlay extends Overlay {
    private static final Set<Integer> LOG_IDS = ImmutableSet.of(
            ItemID.LOGS,
            ItemID.OAK_LOGS,
            ItemID.TEAK_LOGS,
            ItemID.MAHOGANY_LOGS,
            ItemID.CAMPHOR_LOGS,
            ItemID.IRONWOOD_LOGS,
            ItemID.ROSEWOOD_LOGS
    );

    private final Client client;
    private final PlankmakeOverlayConfig config;

    private boolean magicImbueActive;
    private int[] logSlots = new int[0];

    @Inject
    public PlankmakeOverlayOverlay(Client client, PlankmakeOverlayConfig config)
    {
        this.client = client;
        this.config = config;

        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.MANUAL);
        drawAfterInterface(InterfaceID.MAGIC_SPELLBOOK);
        drawAfterInterface(InterfaceID.INVENTORY);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        var inventory = client.getWidget(InterfaceID.Inventory.ITEMS);
        if (inventory == null)
            return null;
        var slots = inventory.getDynamicChildren();

        if (!magicImbueActive)
        {
            var magicImbueWidget = client.getWidget(InterfaceID.MagicSpellbook.MAGIC_IMBUE);
            if (magicImbueWidget != null)
                renderBox(graphics, magicImbueWidget, config.magicImbueColour());
        }

        if (logSlots.length == 0)
            return null;

        var plankmakeWidget = client.getWidget(InterfaceID.MagicSpellbook.PLANK_MAKE);
        if (plankmakeWidget == null)
            return null;

        var plankmakeBounds = plankmakeWidget.getBounds();
        if (plankmakeBounds.isEmpty())
            return null;

        Rectangle lastLog = null;
        Rectangle lastIntersectingLog = null;

        for (var slot : logSlots)
        {
            var itemSlot = slots[slot];
            lastLog = itemSlot.getBounds();

            if (lastLog.intersects(plankmakeBounds))
                lastIntersectingLog = lastLog.intersection(plankmakeBounds);
        }

        if (lastIntersectingLog != null)
        {
            renderBox(graphics, lastIntersectingLog, config.plankmakeColour());
        }
        else if (lastLog != null)
        {
            renderBox(graphics, plankmakeWidget, config.plankmakeColour());

            renderBox(graphics, lastLog, config.plankmakeColour());
        }

        return null;
    }

    public void renderBox(Graphics2D graphics, Widget widget, Color color)
    {
        renderBox(graphics, widget.getBounds(), color);
    }

    private void renderBox(Graphics2D graphics, Rectangle bounds, Color color)
    {
        if (bounds == null || bounds.width <= 0 || bounds.height <= 0)
            return;
        var mousePosition = client.getMouseCanvasPosition();

        var borderColour = new Color(color.getRed(), color.getGreen(), color.getBlue(), 255);
        OverlayUtil.renderHoverableArea(graphics, bounds, mousePosition, color, borderColour, borderColour.darker());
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

        var inv = client.getItemContainer(InventoryID.INV);
        if (inv != null)
            checkInventoryLogs(inv);
    }

    @Subscribe
    public void onItemContainerChanged(ItemContainerChanged event)
    {
        if (event.getContainerId() != InventoryID.INV)
            return;

        checkInventoryLogs(event.getItemContainer());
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
