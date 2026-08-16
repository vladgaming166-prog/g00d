package dev.g00d.client.module;

public enum UiCategory {
	PVP_GOD("PvP God", "Combat & utility tools for competitive play", "⚔"),
	SUPER_BRIDGING("Super Bridging", "Precision bridging and scaffolding helpers", "▣");

	private final String displayName;
	private final String description;
	private final String icon;

	UiCategory(String displayName, String description, String icon) {
		this.displayName = displayName;
		this.description = description;
		this.icon = icon;
	}

	public String getDisplayName() {
		return displayName;
	}

	public String getDescription() {
		return description;
	}

	public String getIcon() {
		return icon;
	}
}
