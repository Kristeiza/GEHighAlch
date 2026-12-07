
package com.macovitch;

import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;

import net.runelite.api.Client;
import net.runelite.api.ItemComposition;
import net.runelite.api.events.ScriptCallbackEvent;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.QuantityFormatter;

@Slf4j
@PluginDescriptor(
		name = "GE High Alch",
		description = "Displays High Alchemy values in Grand Exchange buy and sell offers",
		tags = {"grand exchange", "high alchemy", "alch"}
)
public class GeAlchDisplayPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	@Override
	protected void startUp()
	{
		log.info("GE High Alch started");
	}

	@Override
	protected void shutDown()
	{
		log.info("GE High Alch stopped");
	}

	@Subscribe(priority = -100)
	public void onScriptCallbackEvent(ScriptCallbackEvent event)
	{
		String eventName = event.getEventName();

		if (!"geBuyExamineText".equals(eventName)
				&& !"geSellExamineText".equals(eventName))
		{
			return;
		}

		int itemId = client.getVarpValue(
				VarPlayerID.TRADINGPOST_SEARCH
		);

		if (itemId <= 0)
		{
			return;
		}

		ItemComposition item = itemManager.getItemComposition(itemId);

		if (item == null)
		{
			return;
		}

		int highAlchValue = item.getHaPrice();

		Object[] stack = client.getObjectStack();
		int stackSize = client.getObjectStackSize();

		if (stack == null || stackSize <= 0)
		{
			return;
		}

		Object currentText = stack[stackSize - 1];

		if (!(currentText instanceof String))
		{
			return;
		}

		String examineText = (String) currentText;

		// Prevent duplicate additions
		if (examineText.contains("High Alch:"))
		{
			return;
		}

		String alchText = "<br>High Alch: "
				+ QuantityFormatter.formatNumber(highAlchValue)
				+ " gp";

		stack[stackSize - 1] = examineText + alchText;

		log.debug("Added High Alch value for {}: {}",
				item.getName(), highAlchValue);
	}
}
