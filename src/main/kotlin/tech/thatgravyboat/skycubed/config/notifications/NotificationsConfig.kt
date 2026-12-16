package tech.thatgravyboat.skycubed.config.notifications

import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.lib.utils.config.translation

object NotificationsConfig : CategoryKt("notifications") {
    override val name: TranslatableValue = Translated("skycubed.config.notifications")
    override val baseTranslation: String = name.translation

    var vanillaToasts by boolean(false) {
        translation = "vanilla_toasts"
    }

    init {
        separator {
            translation = "hypixel_separator"
        }
    }

    val friendJoinLeave = obj("friendJoinLeave", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.friend_join_leave"
    }

    val guildJoinLeave = obj("guildJoinLeave", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.guild_join_leave"
    }

    init {
        separator {
            translation = "hoppity_separator"
        }
    }

    val hoppityYouFound = obj("hoppityYouFound", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.hoppity.you_found"
    }

    val hoppityEggAppeared = obj("hoppityEggAppeared", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.hoppity.egg_appeared"
    }

    init {
        separator {
            translation = "mining_separator"
        }
    }

    val skymall = obj("skymall", NotificationObject(hideMessage = true, showAsToast = true, toastDuration = 10000)) {
        translation = "${baseTranslation}.skymall"
    }

    val monolith = obj("monolith", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.monolith"
    }

    init {
        separator {
            translation = "rift_separator"
        }
    }

    val riftOrb = obj("riftOrb", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.rift_orb"
    }

    init {
        separator {
            translation = "misc_separator"
        }
    }

    val blocksInTheWay = obj("blocksInTheWay", NotificationObject(hideMessage = true)) {
        translation = "${baseTranslation}.blocks_in_the_way"
    }

    val warping = obj("warping", NotificationObject(hideMessage = true)) {
        translation = "${baseTranslation}.warping"
    }

    val combo = obj("combo", NotificationObject(hideMessage = true, showAsToast = true, toastDuration = 1500)) {
        translation = "${baseTranslation}.combo"
    }

    val fishing = obj("fishing", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.fishing"
    }

    val gifts = obj("gifts", NotificationObject(hideMessage = true, showAsToast = true)) {
        translation = "${baseTranslation}.gifts"
    }

    var enableNotificationsWidget by boolean(true) {
        translation = "enable_notifications_widget"
    }

}
