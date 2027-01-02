package tech.thatgravyboat.skycubed.features.equipment

import me.owdding.ktmodules.Module
import me.owdding.lib.compat.IconographicCompat
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.resources.Identifier
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.render.RenderScreenForegroundEvent
import tech.thatgravyboat.skyblockapi.api.events.screen.ScreenMouseClickEvent
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.api.location.SkyBlockIsland
import tech.thatgravyboat.skyblockapi.api.profile.items.equipment.EquipmentAPI
import tech.thatgravyboat.skyblockapi.api.profile.items.equipment.EquipmentSlot
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McFont
import tech.thatgravyboat.skyblockapi.platform.drawSprite
import tech.thatgravyboat.skyblockapi.platform.showTooltip
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.screens.ScreensConfig
import tech.thatgravyboat.skycubed.utils.getTooltipLines

@Module
object EquipmentManager {

    private val slotTexture = Identifier.withDefaultNamespace("container/slot")
    private val necklaceTexture = SkyCubed.id("equipment/necklace")
    private val cloakTexture = SkyCubed.id("equipment/cloak")
    private val beltTexture = SkyCubed.id("equipment/belt")
    private val glovesTexture = SkyCubed.id("equipment/gloves")

    private var lastX: Int = 0
    private var lastY: Int = 0

    private val isEnabled: Boolean get() = ScreensConfig.equipment && LocationAPI.isOnSkyBlock

    //~ if >=26.4 ', mouseX: Int, mouseY: Int' -> '/*, mouseX: Int, mouseY: Int*/'
    fun onExtractScreen(screen: InventoryScreen, graphics: GuiGraphicsExtractor, left: Int, top: Int/*, mouseX: Int, mouseY: Int*/) {
        if (!this.isEnabled) return
        replaceSlot(screen.menu)

        val mouseX = graphics.mouseX()
        val mouseY = graphics.mouseY()

        lastX = left
        lastY = top

        val leftPos = lastX + 76
        val topPos = lastY + 7

        EquipmentSlot.entries.forEachIndexed { index, slot ->
            val y = topPos + index * 18
            graphics.drawSprite(slotTexture, leftPos, y, 18, 18)
            val stack = EquipmentAPI.islandEquipment[slot] ?: ItemStack.EMPTY
            if (mouseX in leftPos + 1..leftPos + 16 && mouseY in y + 1..y + 16) {
                graphics.fill(leftPos + 1, y + 1, leftPos + 17, y + 17, -2130706433)
            }
            if (stack.isEmpty) {
                graphics.drawSprite(getEmptySlotTexture(slot), leftPos + 1, y + 1, 16, 16)
            } else {
                graphics.item(stack, leftPos + 1, y + 1)
                graphics.itemDecorations(McFont.self, stack, leftPos + 1, y + 1)
            }
        }
    }

    @Subscription
    private fun onRenderForeground(event: RenderScreenForegroundEvent) {
        if (!this.isEnabled) return
        if (event.screen !is InventoryScreen) return
        val x = lastX + 76
        val y = lastY + 7
        val [mouseX, mouseY] = McClient.mouse
        EquipmentSlot.entries.forEachIndexed { index, slot ->
            val slotY = y + index * 18
            if (mouseX.toInt() in x + 1..x + 16 && mouseY.toInt() in slotY + 1..slotY + 16) {
                val stack = EquipmentAPI.islandEquipment[slot]?.takeIf { !it.isEmpty } ?: return
                IconographicCompat.withItem(stack) {
                    val tooltip = stack.getTooltipLines()
                    event.graphics.showTooltip(Text.multiline(tooltip), mouseX.toInt(), mouseY.toInt())
                }
            }
        }
    }

    @Subscription
    private fun onMouseClick(event: ScreenMouseClickEvent) {
        if (!this.isEnabled) return
        if (event.screen !is InventoryScreen) return
        val x = lastX + 76
        val y = lastY + 7
        EquipmentSlot.entries.forEachIndexed { index, _ ->
            val slotY = y + index * 18
            if (event.x.toInt() in x + 1..x + 16 && event.y.toInt() in slotY + 1..slotY + 16) {
                if (ScreensConfig.equipmentShowSetsOnClick && !SkyBlockIsland.THE_RIFT.inIsland()) {
                    McClient.sendCommand("equipment")
                } else {
                    McClient.sendCommand("stats")
                }
            }
        }
    }

    private fun getEmptySlotTexture(slot: EquipmentSlot): Identifier = when (slot) {
        EquipmentSlot.NECKLACE -> necklaceTexture
        EquipmentSlot.CLOAK -> cloakTexture
        EquipmentSlot.BELT -> beltTexture
        EquipmentSlot.GLOVES -> glovesTexture
    }

    private fun replaceSlot(menu: AbstractContainerMenu) {
        if (menu.slots.size < 46) return
        if (menu.slots[45] is HiddenSlot) return
        menu.slots[45] = HiddenSlot(menu.slots[45]) { !isEnabled }
    }

    //? if >= 26.4 {
    fun initReplaceSlot() {
        if (!this.isEnabled) return
        val player = McClient.self.player ?: return
        replaceSlot(player.inventoryMenu)
    }
    //?}

    //~ if >= 26.4 '/*, slot.section*/' -> ', slot.section'
    private class HiddenSlot(val slot: Slot, val isEnabled: () -> Boolean = { false }) : Slot(slot.container, slot.index, slot.x, slot.y, slot.section) {
        override fun isActive(): Boolean = isEnabled() && slot.isActive
        override fun getNoItemIcon(): Identifier? = this.slot.noItemIcon
        override fun setByPlayer(itemStack: ItemStack, itemStack2: ItemStack) = this.slot.setByPlayer(itemStack, itemStack2)
    }
}
