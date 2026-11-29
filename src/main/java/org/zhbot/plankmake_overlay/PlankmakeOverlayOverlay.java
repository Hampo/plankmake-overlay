package org.zhbot.plankmake_overlay;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

import javax.inject.Inject;
import java.awt.*;

public class PlankmakeOverlayOverlay extends Overlay {
    private final Client client;
    private final PlankmakeOverlayPlugin plugin;
    private final PlankmakeOverlayConfig config;

    @Inject
    public PlankmakeOverlayOverlay(Client client, PlankmakeOverlayPlugin plugin, PlankmakeOverlayConfig config)
    {
        this.client = client;
        this.plugin = plugin;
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

        if (!plugin.isMagicImbueActive())
        {
            var magicImbueWidget = client.getWidget(InterfaceID.MagicSpellbook.MAGIC_IMBUE);
            if (magicImbueWidget != null)
                renderBox(graphics, magicImbueWidget, config.magicImbueColour());
        }

        var logSlots = plugin.getLogSlots();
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
        else
        {
            renderBox(graphics, plankmakeWidget, config.plankmakeColour());

            renderBox(graphics, lastLog, config.logColour());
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
}
