package tech.thatgravyboat.skycubed.features.equipment.wardobe

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import earth.terrarium.olympus.client.components.Widgets
import earth.terrarium.olympus.client.components.renderers.WidgetRenderers
import earth.terrarium.olympus.client.constants.MinecraftColors
import earth.terrarium.olympus.client.ui.UIConstants
import me.owdding.lib.builder.DisplayFactory
import me.owdding.lib.builder.LayoutBuilder
import me.owdding.lib.builder.LayoutFactory
import me.owdding.lib.displays.Display
import me.owdding.lib.displays.Displays
import me.owdding.lib.displays.asWidget
import me.owdding.lib.displays.withIconographicCompat
import me.owdding.lib.displays.withPadding
import me.owdding.lib.displays.withTooltip
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.layouts.FrameLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.gui.screens.inventory.ContainerScreen
import net.minecraft.client.gui.screens.inventory.MenuAccess
import net.minecraft.resources.Identifier
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.item.ItemStack
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.ArmorWardrobeAPI
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.WardrobeSlot
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.platform.applyBackgroundBlur
import tech.thatgravyboat.skyblockapi.utils.text.CommonText
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.api.ExtraDisplays
import tech.thatgravyboat.skycubed.config.screens.WardrobeConfig
import tech.thatgravyboat.skycubed.utils.DisplayEntityPlayer
import tech.thatgravyboat.skycubed.utils.click
import tech.thatgravyboat.skycubed.utils.getTooltipLines
import java.util.concurrent.CompletableFuture

private const val BUTTON_SPACING = 3
private const val CARD_SPACING = 6
private const val ASPECT_RATIO = 3.0 / 2.0

private const val BACKGROUND_COLOR = 0xA0000000u
private const val BACKGROUND_COLOR_HOVERED = 0xD0444444u
private const val HOVER_COLOR = 0xFFAAAAAAu
private const val SELECTED_COLOR = 0xFFFFFFFFu
private const val BACKGROUND_RADIUS = 10f

private const val GO_BACK_SLOT = 48
private const val CLOSE_SLOT = 49
private const val NEXT_PAGE_SLOT = 53
private const val PREV_PAGE_SLOT = 45

private val HELMET_SMALL = SkyCubed.id("equipment/helmet_small")
private val CHESTPLATE_SMALL = SkyCubed.id("equipment/chestplate_small")
private val LEGGINGS_SMALL = SkyCubed.id("equipment/leggings_small")
private val BOOTS_SMALL = SkyCubed.id("equipment/boots_small")

object WardrobeScreen : Screen(CommonText.EMPTY) {

    private val TITLE by lazy {
        ExtraDisplays.background(
            BACKGROUND_COLOR, BACKGROUND_RADIUS,
            Displays.padding(
                30, 30, 8, 8,
                Displays.text(
                    Text.join(
                        Text.of("Wardrobe").withColor(TextColor.WHITE),
                        Text.of(" ʙʏ ꜱᴋʏᴄᴜʙᴇᴅ").withColor(TextColor.GRAY),
                    ),
                ),
            ),
        ).asWidget()
    }

    var screen: Screen? = null
        set(value) {
            if (field != value) {
                field = value
                if (value == null) {
                    pendingSlot = null
                    removed()
                } else {
                    val slot = pendingSlot.takeIf { System.currentTimeMillis() - pendingSince < 1000 }
                    pendingSlot = null
                    slot?.let { (value as? MenuAccess<*>)?.menu?.selectSlot(it) }
                }
            }
        }

    var currentPage = 0
    private var pendingSlot: Int? = null
    private var pendingSince = 0L

    override fun init() {
        val uiHeight = (this.height * 0.9).toInt()
        val uiWidth = ((uiHeight * (16.0 / 9.0)).toInt()).coerceAtMost(this.width) - 90

        val displayWidth = (uiWidth / 9.0).toInt()

        val footer = LayoutFactory.horizontal(BUTTON_SPACING) {
            val menu = (screen as? MenuAccess<*>)?.menu

            createButton(UIConstants.DARK_BUTTON, "Back") {
                menu?.let { it.click(it.slots[GO_BACK_SLOT]) }
            }

            createButton(UIConstants.DANGER_BUTTON, "Close") {
                menu?.let { it.click(it.slots[CLOSE_SLOT]) }
            }

            createButton(UIConstants.PRIMARY_BUTTON, "Edit") {
                WardrobeFeature.isEditing = true
                this@WardrobeScreen.removed()
                val current = screen
                val chest = (current as? MenuAccess<*>)?.menu as? ChestMenu
                val player = McPlayer.self
                if (current !is AbstractContainerScreen<*> && chest != null && player != null) {
                    McClient.setScreen(ContainerScreen(chest, player.inventory, current.title))
                }
            }
        }


        val rows = LayoutFactory.vertical(CARD_SPACING) {
            ArmorWardrobeAPI.slots.chunked(9).forEachIndexed { page, slots ->
                horizontal(CARD_SPACING) {
                    slots.forEach { widget(it.getButton(displayWidth, page + 1)) }
                }
            }
        }

        FrameLayout.centerInRectangle(rows, 0, 0, this.width, this.height)
        FrameLayout.centerInRectangle(TITLE, 0, rows.y - TITLE.height - CARD_SPACING, this.width, TITLE.height)
        FrameLayout.centerInRectangle(footer, 0, rows.y + rows.height + CARD_SPACING, this.width, footer.height)

        TITLE.visitWidgets(this::addRenderableWidget)
        rows.visitWidgets(this::addRenderableWidget)
        footer.visitWidgets(this::addRenderableWidget)
    }

    private fun WardrobeSlot.getButton(displayWidth: Int, pageNumber: Int) = Widgets.button {
        val displayHeight = (displayWidth * ASPECT_RATIO).toInt()
        it.withRenderer { graphics, context, _ ->
            val hovered = context.mouseX in context.x until context.x + context.width &&
                context.mouseY in context.y until context.y + context.height

            val entityDisplay = Displays.entity(
                DisplayEntityPlayer(CompletableFuture.completedFuture(McPlayer.skin), slots, pageNumber != currentPage),
                displayWidth, displayHeight,
                (displayWidth / 2.0).toInt(),
                context.mouseX.toFloat() - context.x, context.mouseY.toFloat() - context.y,
            )

            if (WardrobeConfig.textured) {
                entityDisplay.extract(graphics, context.x, context.y)
            } else {
                ExtraDisplays.background(
                    when {
                        hovered -> BACKGROUND_COLOR_HOVERED
                        else -> BACKGROUND_COLOR
                    },
                    BACKGROUND_RADIUS,
                    when {
                        hovered -> HOVER_COLOR
                        id == ArmorWardrobeAPI.currentSlot -> SELECTED_COLOR
                        else -> 0x0u
                    },
                    entityDisplay,
                ).extract(graphics, context.x, context.y)
            }
            val yOffset = if (WardrobeConfig.textured) 0 else 5
            getTooltips(this, displayWidth, displayHeight).extract(graphics, context.x, context.y + yOffset)
        }
        it.withTexture(
            when {
                WardrobeConfig.textured && id == ArmorWardrobeAPI.currentSlot -> UIConstants.PRIMARY_BUTTON
                WardrobeConfig.textured && pageNumber != currentPage -> UIConstants.DARK_BUTTON
                WardrobeConfig.textured -> UIConstants.BUTTON
                else -> null
            },
        )
        it.withSize(displayWidth, displayHeight)
        it.withCallback {
            (screen as? MenuAccess<*>)?.menu?.selectSlot(id, slots.any { !it.isEmpty })
        }
    }

    private fun AbstractContainerMenu.selectSlot(id: Int, equip: Boolean = true) {
        val page = (id - 1) / 9 + 1
        pendingSlot = id.takeIf { equip && page != currentPage }
        pendingSince = System.currentTimeMillis()
        when {
            page > currentPage -> click(slots[NEXT_PAGE_SLOT])
            page < currentPage -> click(slots[PREV_PAGE_SLOT])
            equip -> click(slots[(id - 1) % 9 + 36])
        }
    }

    fun clickWardrobeSlot(slotIndex: Int) {
        pendingSlot = null
        (screen as? MenuAccess<*>)?.menu?.let { menu ->
            menu.click(menu.slots[slotIndex])
        }
    }

    private fun getTooltips(slot: WardrobeSlot, width: Int, height: Int) = when (WardrobeConfig.tooltipType) {
        WardrobeTooltipType.MINIMAL -> getSmallTooltip(slot)
        WardrobeTooltipType.WHOLE -> getWholeTooltip(slot, width, height)
        else -> Displays.empty()
    }

    private fun getSmallTooltip(slot: WardrobeSlot) = DisplayFactory.vertical(spacing = 1) {
        fun icon(loc: Identifier, i: Int): Display {
            val stack = slot.slots.getOrNull(i)
            val display = Displays.sprite(loc, 10, 10).withTooltip(stack?.takeUnless(ItemStack::isEmpty)?.getTooltipLines())
            return if (stack != null) display.withIconographicCompat(stack) else display
        }

        display(icon(HELMET_SMALL, 0))
        display(icon(CHESTPLATE_SMALL, 1))
        display(icon(LEGGINGS_SMALL, 2))
        display(icon(BOOTS_SMALL, 3))
    }.withPadding(2)

    private fun getWholeTooltip(slot: WardrobeSlot, width: Int, height: Int) = DisplayFactory.vertical(spacing = 1) {
        val boxHeight = height / 4
        slot.slots.forEach {
            display(Displays.empty(width, boxHeight).withTooltip(it.takeUnless(ItemStack::isEmpty)?.getTooltipLines()).withIconographicCompat(it))
        }
    }.withPadding(2)

    override fun extractBackground(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
    ) {
        graphics.applyBackgroundBlur()
        this.extractTransparentBackground(graphics)
    }

    private fun LayoutBuilder.createButton(
        sprite: WidgetSprites,
        text: String,
        callback: () -> Unit,
    ) = Widgets.button()
        .withTexture(sprite)
        .withSize(60, 20)
        .withRenderer(
            WidgetRenderers.text<AbstractWidget>(Text.of(text))
                .withColor(MinecraftColors.WHITE)
                .withCenterAlignment(),
        )
        .withCallback {
            pendingSlot = null
            callback()
        }
        .let(::widget)

    enum class WardrobeTooltipType : Translatable {
        NONE,
        MINIMAL,
        WHOLE,
        ;

        override fun getTranslationKey(): String = "skycubed.config.screens.wardrobe.tooltip_type.${name.lowercase()}"
    }
}
