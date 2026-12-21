package tech.thatgravyboat.skycubed.features.equipment.wardobe

import com.mojang.blaze3d.platform.InputConstants
import me.owdding.ktmodules.Module
import me.owdding.lib.events.ItemListEvent
import me.owdding.lib.utils.MeowddingKeybind
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.render.RenderScreenBackgroundEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenInitializedEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenKeyPressedEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenMouseClickEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenMouseReleasedEvent
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.ArmorWardrobeAPI
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.WardrobeSlot
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.regex.RegexUtils.match
import tech.thatgravyboat.skyblockapi.utils.text.TextProperties.stripped
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.screens.WardrobeConfig
import tech.thatgravyboat.skycubed.features.equipment.wardobe.WardrobeScreen.probablyHasBackArrow
import tech.thatgravyboat.skycubed.utils.Utils
import tech.thatgravyboat.skycubed.utils.Utils.fullyRender

@Module
object WardrobeFeature {

    private val regex = Regex("\\((?<currentPage>\\d+)/\\d+\\) Armor Sets")
    var isEditing = false

    val wardrobeKeyBinds: MutableMap<MeowddingKeybind, Int> = mutableMapOf()

    private var lastWidth = -1
    private var lastHeight = -1
    private var lastTitle = ""
    private var currentPage = -1
    private var lastSlotsHash = 0

    init {
        for (slot in 1..9) {
            wardrobeKeyBinds[
                MeowddingKeybind(
                    SkyCubed.id("wardrobe"),
                    "skycubed.key.wardrobe.slot.$slot",
                    InputConstants.UNKNOWN.value
                )
            ] = slot + 35
        }
        wardrobeKeyBinds[
            MeowddingKeybind(
                SkyCubed.id("wardrobe"),
                "skycubed.key.wardrobe.prev_page",
                InputConstants.UNKNOWN.value
            )
        ] = 45
        wardrobeKeyBinds[
            MeowddingKeybind(
                SkyCubed.id("wardrobe"),
                "skycubed.key.wardrobe.next_page",
                InputConstants.UNKNOWN.value
            )
        ] = 53
    }

    private fun List<WardrobeSlot>.contentHash(): Int {
        var result = 1

        for (slot in this) {
            result = 31 * result + slot.id
            result = 31 * result + slot.locked.hashCode()

            for (stack in slot.slots) {
                result = 31 * result + ItemStack.hashItemAndComponents(stack)
                result = 31 * result + stack.count
            }
        }

        return result
    }

    @Subscription
    private fun onContainerRender(event: RenderScreenBackgroundEvent) {
        if (!event.screen.isEnabled() || isEditing) return

        val title = event.screen.title.stripped
        if (title != lastTitle) {
            lastTitle = title
            currentPage = -1
            regex.match(title, "currentPage") { (page) ->
                currentPage = page.toIntOrNull() ?: 0
            }
        }

        if (currentPage == -1) return

        event.cancel()

        WardrobeScreen.currentPage = currentPage

        val slots = ArmorWardrobeAPI.slots
        val slotsHash = slots.contentHash()
        val width = event.screen.width
        val height = event.screen.height
        val screen = event.screen
        val menu = (screen as? AbstractContainerScreen<*>)?.menu

        if (
            slotsHash != lastSlotsHash ||
            width != lastWidth ||
            height != lastHeight ||
            screen !== WardrobeScreen.screen ||
            menu?.stateId != WardrobeScreen.menu?.stateId
        ) {
            lastSlotsHash = slotsHash
            lastWidth = width
            lastHeight = height

            WardrobeScreen.setScreen(screen, menu)
            WardrobeScreen.slots = slots
            WardrobeScreen.init(width, height)
        }

        val (mouseX, mouseY) = McClient.mouse
        WardrobeScreen.fullyRender(event.graphics, mouseX.toInt(), mouseY.toInt(), 0f)
    }

    @Subscription
    private fun onContainerClick(event: ScreenMouseClickEvent.Pre) {
        if (!event.screen.isEnabled() || isEditing) return
        event.cancel()

        WardrobeScreen.mouseClicked(MouseButtonEvent(event.x, event.y, MouseButtonInfo(event.button, 0)), false)
    }

    @Subscription
    private fun onContainerClick(event: ScreenMouseReleasedEvent.Pre) {
        if (!event.screen.isEnabled() || isEditing) return
        event.cancel()

        WardrobeScreen.mouseReleased(MouseButtonEvent(event.x, event.y, MouseButtonInfo(event.button, 0)))
    }

    @Subscription
    private fun onContainerKey(event: ScreenKeyPressedEvent.Pre) {
        if (!event.screen.isEnabled()) return

        event.cancel()

        val shouldClose = event.key == InputConstants.KEY_ESCAPE || McClient.options.keyInventory.matches(KeyEvent(event.key, event.modifiers, 0))

        if (isEditing) {
            if (shouldClose) {
                isEditing = false
            }
        } else {
            if (shouldClose) {
                event.screen.onClose()
                WardrobeScreen.removed()
            }
        }

        val clickedWardrobeKey = wardrobeKeyBinds.keys.firstOrNull {
            it.matches(event)
        }

        if (clickedWardrobeKey != null) {
            val slotIndex = wardrobeKeyBinds[clickedWardrobeKey] ?: return
            WardrobeScreen.clickWardrobeSlot(slotIndex)
        }
    }

    @Subscription
    private fun onScreenInit(event: ScreenInitializedEvent) {
        if (event.screen.isEnabled()) {
            ScreenEvents.remove(event.screen).register {
                Utils.resetCursor()
            }
        } else {
            isEditing = false
            if (event.screen !is WardrobeScreen) {
                probablyHasBackArrow = event.screen is ContainerScreen
            }
        }
    }

    @Subscription
    private fun onItemListOverlay(event: ItemListEvent.RegisterExcludedScreen) {
        if (event.screen == WardrobeScreen.screen && !isEditing) {
            event.exclude("SkyCubed Wardrobe")
        }
    }

    private fun Screen.isEnabled() = regex.match(this.title.stripped) && WardrobeConfig.enabled
}
