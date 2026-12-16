package tech.thatgravyboat.skycubed.config.screens

import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt

object ScreensConfig : CategoryKt("screens") {
    override val name: TranslatableValue = Translated("skycubed.config.screens")
    override val baseTranslation: String = name.translation

    var equipment by boolean(true) {
        translation = "equipment"
    }

    var equipmentShowSetsOnClick by boolean(false) {
        translation = "equipmentShowSetsOnClick"
    }

    init {
        obj("wardrobe", WardrobeConfig) { translation = "${baseTranslation}.wardrobe" }
    }
}
