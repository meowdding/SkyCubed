package tech.thatgravyboat.skycubed.config.items

import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt

object ItemsConfig : CategoryKt("items") {
    override val name: TranslatableValue = Translated("skycubed.config.items")
    override val baseTranslation: String = name.translation

    var itembars by boolean(true) {
        translation = "itembars"
    }

    var cooldowns by boolean(true) {
        translation = "cooldowns"
    }
}
