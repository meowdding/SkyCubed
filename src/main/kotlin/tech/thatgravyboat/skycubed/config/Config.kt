package tech.thatgravyboat.skycubed.config

import com.google.gson.JsonObject
import com.teamresourceful.resourcefulconfig.api.types.info.ResourcefulConfigLink
import com.teamresourceful.resourcefulconfig.api.types.options.TranslatableValue
import com.teamresourceful.resourcefulconfigkt.api.ConfigKt
import me.owdding.lib.overlays.EditOverlaysScreen
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen
import org.intellij.lang.annotations.Language
import tech.thatgravyboat.skyblockapi.api.events.info.ActionBarWidget
import tech.thatgravyboat.skyblockapi.api.events.render.HudElement
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McScreen
import tech.thatgravyboat.skyblockapi.utils.json.getPath
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.chat.ChatConfig
import tech.thatgravyboat.skycubed.config.items.ItemsConfig
import tech.thatgravyboat.skycubed.config.notifications.NotificationsConfig
import tech.thatgravyboat.skycubed.config.overlays.OverlaysConfig
import tech.thatgravyboat.skycubed.config.rendering.RenderingConfig
import tech.thatgravyboat.skycubed.config.screens.ScreensConfig
import tech.thatgravyboat.skycubed.features.notifications.NotificationsScreen
import tech.thatgravyboat.skycubed.features.screens.SackHudEditScreen
import java.util.function.UnaryOperator

object Config : ConfigKt("skycubed/config") {
    override val name: TranslatableValue = Literal("SkyCubed (v${SkyCubed.mod.metadata.version.friendlyString})")
    override val baseTranslation: String = "skycubed.config.general" 
    override val description: TranslatableValue = Literal("SkyBlock UI overhaul mod.")
    override val links: Array<ResourcefulConfigLink> = arrayOf(
        ResourcefulConfigLink.create(
            "https://modrinth.com/project/skycubed",
            "modrinth",
            TranslatableValue("Modrinth", "skycubed.config.info.modrinth"),
        ),
        ResourcefulConfigLink.create(
            "https://github.com/ThatGravyBoat/SkyCubed",
            "code",
            TranslatableValue("GitHub", "skycubed.config.info.github"),
        ),
    )

    init {
        category(OverlaysConfig)
        category(ScreensConfig)
        category(ItemsConfig)
        category(ChatConfig)
        category(NotificationsConfig)
        category(RenderingConfig)
    }

    init {
        separator {
            title = "general_separator"
            description = "general_separator.desc"
        }
    }

    val hiddenActionBarWidgets by select<ActionBarWidget> {
        translation = "hidden_action_bar_widgets"
    }

    val hiddenHudElements by transform(
        select<HudElement> {
            translation = "hidden_hud_elements"
            searchTerms = listOf("health", "armor", "food", "hunger", "effects")
        },
        { it.toTypedArray() },
        { it.toSet() },
    )

    init {
        separator {
            title = "quick_access_separator"
            description = "quick_access_separator.desc"
        }

        button {
            title = "keybinds"
            text = "skycubed.config.button.open"
            onClick {
                McClient.setScreen(KeyBindsScreen(McScreen.self, McClient.options))
            }
        }

        button {
            title = "overlays"
            text = "skycubed.config.button.open"
            onClick {
                McClient.setScreen(EditOverlaysScreen(SkyCubed.MOD_ID, McScreen.self))
            }
        }


        button {
            title = "notifications"
            text = "skycubed.config.button.open"
            onClick {
                McClient.setScreen(NotificationsScreen())
            }
        }

        button {
            title = "sack_hud"
            text = "skycubed.config.button.open"
            onClick {
                McClient.setScreen(SackHudEditScreen())
            }
        }
    }

    //region Patches
    override val patches: Map<Int, UnaryOperator<JsonObject>> = mapOf(
        0 to UnaryOperator { json ->
            fun fix(@Language("JSONPath") path: String) {
                val category = json.getPath(path)?.asJsonObject ?: return
                val background = category.get("background")?.asBoolean ?: true
                val backgroundEnum = if (background) "TEXTURED" else "TRANSLUCENT"
                category.addProperty("background", backgroundEnum)
            }

            fix("overlays.commissions")
            fix("overlays.sack")
            fix("overlays.trophyFish")

            json
        },
    )

    override val version = patches.size
    //endregion
}
