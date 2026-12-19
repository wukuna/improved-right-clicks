package com.improvedmenus;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;

@Singleton
final class ReleaseNotesNotice
{
	static final String RELEASE = "2026-11-23-sidebar-and-previews";
	static final String KEY = "recentChangesSeen";
	private final Client client;
	private final ClientThread thread;
	private final ConfigManager config;
	private final ChatMessageManager chat;
	private volatile boolean active;
	private volatile int generation;

	@Inject
	ReleaseNotesNotice(Client client, ClientThread thread, ConfigManager config, ChatMessageManager chat)
	{
		this.client = client;
		this.thread = thread;
		this.config = config;
		this.chat = chat;
	}

	void startUp()
	{
		active = true;
		int request = ++generation;
		thread.invokeLater(() ->
		{
			if (request == generation)
				showIfLoggedIn();
		});
	}

	void shutDown()
	{
		active = false;
		generation++;
	}

	void showIfLoggedIn()
	{
		if (!active || client.getGameState() != GameState.LOGGED_IN
				|| RELEASE.equals(config.getConfiguration(ImprovedMenusConfig.GROUP, KEY)))
			return;
		chat.queue(QueuedMessage.builder().type(ChatMessageType.CONSOLE).value(
				"[Improved Right-Clicks] Updates:<br>* Find controls under Icons, Actions, Style and General. Changes apply immediately.<br>* Profiles, Undo, saved colors and Right Click Styler compatibility are preserved.<br>* Potion Empty protection no longer hides Empty on fruit baskets or vegetable sacks.<br>* The default No Use on Player list allows filled butterfly and moth jars. Custom lists stay unchanged.")
				.build());
		config.setConfiguration(ImprovedMenusConfig.GROUP, KEY, RELEASE);
	}
}
