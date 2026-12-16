package tech.thatgravyboat.skycubed.config.chat

import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.CategoryKt

object ChatConfig : CategoryKt("chat") {
    override val name: TranslatableValue = Translated("skycubed.config.chat")
    override val baseTranslation: String = name.translation

    var modifyHypixelCommands by boolean(true) {
        translation = "modify_commands"
    }

    var chatColors by boolean(true) {
        translation = "chat_colors"
    }

    var compactChat by boolean(true) {
        translation = "compact_chat"
    }

    val messagesToClean by transform(
        strings(
            "^Profile ID:",
            "^You are playing on profile:",
            "^\\[WATCHDOG ANNOUNCEMENT]",
            "^Watchdog has banned",
            "^Staff have banned an additional",
            "^Blacklisted modifications are a bannable offense!",
            "^Couldn't warp you! Try again later.",
            "^ *A FIRE SALE.*to grab yours!$",
        ) {
            translation = "messages_to_clean"
        },
        { it.map { it.pattern }.toTypedArray() },
        { it.filter(String::isNotEmpty).mapNotNull { runCatching { Regex(it) }.getOrNull() } },
    )
}
