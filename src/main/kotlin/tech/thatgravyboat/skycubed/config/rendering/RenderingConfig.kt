package tech.thatgravyboat.skycubed.config.rendering

import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt

object RenderingConfig : CategoryKt("render") {
    override val name: TranslatableValue = Translated("skycubed.config.rendering")
    override val baseTranslation: String = name.translation

    var showOwnTag by boolean(false) {
        translation = "show_own_tag"
    }

    val customDamage = obj("custom_damage", CustomDamageConfig) {
        translation = "${baseTranslation}.custom_damage"
    }
}
