package com.improvedmenus;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import net.runelite.api.*;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.game.ItemManager;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PotionEmptyProtectionTest
{
	private Client client;
	private ImprovedMenusConfig config;
	private MenuEngine engine;

	@Before
	public void setup()
	{
		client = mock(Client.class);
		config = mock(ImprovedMenusConfig.class, CALLS_REAL_METHODS);
		when(config.potionEmpty()).thenReturn(true);
		engine = Guice.createInjector(new AbstractModule()
		{
			@Override
			protected void configure()
			{
				bind(Client.class).toInstance(client);
				bind(ImprovedMenusConfig.class).toInstance(config);
				bind(ItemManager.class).toInstance(mock(ItemManager.class));
			}
		}).getInstance(MenuEngine.class);
		engine.reload();
	}

	private MenuEntry empty(String name, int id)
	{
		return TestMenus.entry("Empty", name, MenuAction.CC_OP, id, InterfaceID.INVENTORY);
	}

	private String reason(MenuEntry entry)
	{
		return engine.reason(entry, new MenuEntry[] {entry}, MenuRules.plain(entry.getTarget()), entry.getOption(), new MenuEngine.Context());
	}

	private void define(int id, String... actions)
	{
		ItemComposition item = mock(ItemComposition.class);
		when(item.getInventoryActions()).thenReturn(actions);
		when(client.getItemDefinition(id)).thenReturn(item);
	}

	@Test
	public void fruitBasketsAndVegetableSacksKeepEmptyAtEveryFillLevel()
	{
		define(100, "Fill", "Empty", null, null, "Drop");
		for (String name : new String[] {"Strawberries", "Bananas", "Apples", "Oranges", "Tomatoes", "Onions", "Potatoes", "Cabbages"})
			for (int count = 1; count <= 10; count++)
				assertNull(name + "(" + count + ")", reason(empty("<col=ff9040>" + name + "(" + count + ")</col>", 100)));
	}

	@Test
	public void potionsStayProtectedWhenDrinkIsNotInTheVisibleMenu()
	{
		define(200, "Drink", null, null, "Empty", "Drop");
		for (int dose = 1; dose <= 4; dose++)
		{
			assertNotNull(reason(empty("Prayer potion(" + dose + ")", 200)));
			assertNotNull(reason(empty("Saradomin brew(" + dose + ")", 200)));
			assertNotNull(reason(empty("Super restore(" + dose + ")", 200)));
		}
	}

	@Test
	public void neighboringPotionDoesNotHideBasketEmpty()
	{
		define(100, "Fill", "Empty", null, null, "Drop");
		define(200, "Drink", null, null, "Empty", "Drop");
		MenuEntry basket = empty("Strawberries(5)", 100);
		MenuEntry drink = TestMenus.entry("Drink", "Prayer potion(4)", MenuAction.CC_OP, 200, InterfaceID.INVENTORY);
		assertNull(engine.reason(basket, new MenuEntry[] {basket, drink}, "Strawberries(5)", "Empty", new MenuEngine.Context()));
	}

	@Test
	public void missingDefinitionsDoNotHideActions()
	{
		assertNull(reason(empty("Prayer potion(4)", -1)));
		assertNull(reason(empty("Prayer potion(4)", 300)));
		define(301, (String[]) null);
		assertNull(reason(empty("Prayer potion(4)", 301)));
	}

	@Test
	public void disabledProtectionAndExceptionsStillWin()
	{
		define(200, "Drink", null, null, "Empty", "Drop");
		when(config.potionEmpty()).thenReturn(false);
		assertNull(reason(empty("Prayer potion(4)", 200)));
		when(config.potionEmpty()).thenReturn(true);
		when(config.exceptions()).thenReturn("Prayer potion*");
		engine.reload();
		assertNull(reason(empty("Prayer potion(4)", 200)));
	}
}
