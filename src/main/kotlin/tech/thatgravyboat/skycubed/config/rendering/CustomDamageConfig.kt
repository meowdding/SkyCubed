package tech.thatgravyboat.skycubed.config.rendering

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt
import tech.thatgravyboat.skycubed.features.misc.IconMode

object CustomDamageConfig : ObjectKt() {
    override val baseTranslation: String = "skycubed.config.rendering.custom_damage"
    
    var enabled by boolean(false) {
        translation = "enabled"
    }

    var shadow by boolean(true) {
        translation = "shadow"
    }

    var combining by boolean(true) {
        translation = "combining"
    }

    var combineThreshold by float(2F) {
        range = 0F..4F
        slider = true
        translation = "combineThreshold"
    }

    var precision by int(1) {
        translation = "precision"
        range = 1..3
    }

    var timeout by double(3.0) {
        translation = "timeout"
    }

    var fullTimeout by double(10.0) {
        translation = "fullTimeout"
    }

    var droppingTags by boolean(true) {
        translation = "droppingTags"
    }

    var fadingTags by boolean(true) {
        translation = "fadingTags"
    }

    var icons by enum(IconMode.BOTH) {
        translation = "icons"
    }
}
