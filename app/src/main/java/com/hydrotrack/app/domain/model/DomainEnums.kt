package com.hydrotrack.app.domain.model

enum class GrowthStage(
    val displayName: String,
    val shortLabel: String,
    val stageIndex: Int
) {
    GERMINATION("Germination", "Germination", 0),
    SEEDLING("Seedling / Plug", "Seedling", 1),
    VEGETATIVE("Transplant / Vegetative", "Vegetative", 2),
    HARVEST_READY("Harvest Ready", "Harvest Ready", 3)
}

enum class SystemType(val displayName: String) {
    KRATKY("Kratky"),
    NFT("NFT"),
    DWC("DWC");

    companion object {
        fun fromName(value: String): SystemType =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: KRATKY
    }
}

enum class CultivarPreset(val displayName: String) {
    OLMETIE("Olmetie"),
    ROMAINE("Romaine"),
    LOOSE_LEAF("Loose-leaf"),
    BUTTERHEAD("Butterhead"),
    CUSTOM("Custom");

    companion object {
        fun fromCultivar(cultivar: String): CultivarPreset =
            entries.firstOrNull {
                it != CUSTOM && it.displayName.equals(cultivar.trim(), ignoreCase = true)
            } ?: CUSTOM
    }
}

enum class NutrientActionType(val displayName: String) {
    TOP_UP("Top-Up"),
    FULL_SOLUTION_CHANGE("Full Solution Change"),
    READING_ONLY("Reading Only");

    companion object {
        fun fromName(value: String): NutrientActionType =
            entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true)
            } ?: READING_ONLY
    }
}

enum class ThemeMode(val displayName: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: SYSTEM
    }
}

enum class PhStatus(val label: String) {
    OPTIMAL("Optimal (5.5–6.5)"),
    WARNING("Borderline"),
    CRITICAL("Out of Range")
}
