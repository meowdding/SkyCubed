package tech.thatgravyboat.skycubed.config.notifications

import com.teamresourceful.resourcefulconfigkt.api.ObjectKt

class NotificationObject(
    hideMessage: Boolean = true,
    showAsToast: Boolean = true,
    toastDuration: Int = 5000,
) : ObjectKt() {
    override val baseTranslation: String = NotificationsConfig.baseTranslation

    var hideMessage by boolean("hideChatMessage", hideMessage) {
        translation = "hide_chat_message"
    }

    var showAsToast by boolean(showAsToast) {
        translation = "show_as_toast"
    }

    var toastDuration by int(toastDuration) {
        translation = "toast_duration"
        range = 0..30000
        slider = true
    }

    fun shouldCheck(): Boolean {
        return hideMessage || showAsToast
    }

    fun copy(
        hideMessage: Boolean? = null,
        showAsToast: Boolean? = null,
        toastDuration: Int? = null,
    ): NotificationObject {
        return NotificationObject(
            hideMessage = hideMessage ?: this.hideMessage,
            showAsToast = showAsToast ?: this.showAsToast,
            toastDuration = toastDuration ?: this.toastDuration,
        )
    }

}
