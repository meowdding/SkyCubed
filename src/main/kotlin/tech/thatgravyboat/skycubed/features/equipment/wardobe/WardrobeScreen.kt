package tech.thatgravyboat.skycubed.features.equipment.wardobe

import com.teamresourceful.resourcefulconfig.api.types.info.Translatable
import earth.terrarium.olympus.client.components.Widgets
import earth.terrarium.olympus.client.components.renderers.WidgetRenderers
import earth.terrarium.olympus.client.constants.MinecraftColors
import earth.terrarium.olympus.client.ui.UIConstants
import earth.terrarium.olympus.client.pipelines.pips.OlympusPictureInPictureRenderState
import me.owdding.lib.builder.DisplayFactory
import me.owdding.lib.builder.LayoutBuilder
import me.owdding.lib.builder.LayoutFactory
import me.owdding.lib.displays.*
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.layouts.FrameLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.util.Mth
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.Items
import org.joml.Quaternionf
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.ArmorWardrobeAPI
import tech.thatgravyboat.skyblockapi.api.profile.items.loadout.WardrobeSlot
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.helpers.McClient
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
import java.util.function.Supplier
import java.util.concurrent.CompletableFuture
import kotlin.math.roundToInt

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

    private val batchPlayers = mutableListOf<WardrobePlayerRender>()
    private val tooltipCache = mutableMapOf<Pair<Int, Int>, CachedItemTooltip>()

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
        private set
    var menu: AbstractContainerMenu? = null
        private set

    fun setScreen(screen: Screen, menu: AbstractContainerMenu?) {
        this.screen = screen
        this.menu = menu
    }

    override fun removed() {
        this.screen = null
        this.menu = null
        super.removed()
    }

    var currentPage = 0
    var probablyHasBackArrow = false
    var slots: List<WardrobeSlot> = emptyList()

    override fun init() {
        val uiHeight = (this.height * 0.9).toInt()
        val uiWidth = ((uiHeight * (16.0 / 9.0)).toInt()).coerceAtMost(this.width) - 90

        val displayWidth = (uiWidth / 9.0).toInt()

        val footer = LayoutFactory.horizontal(BUTTON_SPACING) {
            val menu = menu

            val backItem = menu?.slots?.getOrNull(GO_BACK_SLOT)?.item?.item
            if (backItem != Items.AIR) {
                probablyHasBackArrow = backItem == Items.ARROW
            }
            if (probablyHasBackArrow) {
                createButton(UIConstants.DARK_BUTTON, "Back") {
                    menu?.let { it.click(it.slots[GO_BACK_SLOT]) }
                }
            }

            createButton(UIConstants.DANGER_BUTTON, "Close") {
                menu?.let { it.click(it.slots[CLOSE_SLOT]) }
            }

            createButton(UIConstants.PRIMARY_BUTTON, "Edit") {
                WardrobeFeature.isEditing = true
                this@WardrobeScreen.removed()
            }
        }


        val rows = LayoutFactory.vertical(CARD_SPACING) {
            slots.chunked(9).forEachIndexed { page, slots ->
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

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        batchPlayers.clear()
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

        if (batchPlayers.isEmpty()) return

        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = Int.MIN_VALUE
        var bottom = Int.MIN_VALUE
        for (player in batchPlayers) {
            left = minOf(left, player.x)
            top = minOf(top, player.y)
            right = maxOf(right, player.x + player.width)
            bottom = maxOf(bottom, player.y + player.height)
        }
        graphics.guiRenderState.addPicturesInPictureState(WardrobePlayerBatchState(
            players = batchPlayers.toList(),
            x = left,
            y = top,
            width = right - left,
            height = bottom - top,
            scale = batchPlayers.first().scale,
            scissor = ScreenRectangle(left, top, right - left, bottom - top),
        ))
    }

    private fun WardrobeSlot.getButton(displayWidth: Int, pageNumber: Int) = Widgets.button {
        val entity = DisplayEntityPlayer(
            CompletableFuture.completedFuture(McPlayer.skin),
            slots,
        )
        val displayHeight = (displayWidth * ASPECT_RATIO).roundToInt()
        var tooltipDisplay = getTooltips(this, displayWidth, displayHeight)
        var tooltipType = WardrobeConfig.tooltipType
        it.withRenderer { graphics, context, _ ->
            entity.isTransparent = pageNumber != currentPage
            val yaw = Mth.atan2((displayWidth / 2f - (context.mouseX - context.x)).toDouble(), 40.0).toFloat() * 20f
            val pitch = Mth.atan2((displayHeight / 2f - (context.mouseY - context.y)).toDouble(), 40.0).toFloat() * 20f
            entity.yBodyRot = 180f + yaw
            entity.yRot = 180f + yaw * 2f
            entity.xRot = -pitch
            entity.yHeadRot = entity.yRot
            entity.yHeadRotO = entity.yRot
            entity.id = -1
            batchPlayers += WardrobePlayerRender(
                McClient.self.entityRenderDispatcher.getRenderer(entity).createRenderState(entity, 1f),
                context.x,
                context.y,
                displayWidth,
                displayHeight,
                displayWidth / 2f / entity.scale,
                entity.boundingBox.ysize.toFloat(),
                pitch * Mth.DEG_TO_RAD,
            )

            if (!WardrobeConfig.textured) {
                val hovered = context.mouseX >= context.x && context.mouseX < context.x + context.width &&
                    context.mouseY >= context.y && context.mouseY < context.y + context.height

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
                    Displays.empty(displayWidth, displayHeight),
                ).extract(graphics, context.x, context.y)
            }
            val yOffset = if (WardrobeConfig.textured) 0 else 5
            if (tooltipType != WardrobeConfig.tooltipType) {
                tooltipType = WardrobeConfig.tooltipType
                tooltipDisplay = getTooltips(this, displayWidth, displayHeight)
            }
            tooltipDisplay.extract(graphics, context.x, context.y + yOffset)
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
            menu?.let { menu ->
                if (pageNumber > currentPage) {
                    menu.click(menu.slots[NEXT_PAGE_SLOT])
                } else if (pageNumber < currentPage) {
                    menu.click(menu.slots[PREV_PAGE_SLOT])
                } else if (!slots.all { slot -> slot.isEmpty }) {
                    val index = (id - 1) % 9
                    menu.click(menu.slots[index + 36])
                }
            }
        }
    }

    fun clickWardrobeSlot(slotIndex: Int) {
        menu?.let { menu ->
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
            val display = Displays.sprite(loc, 10, 10).withTooltip(stack?.let { getTooltipLines(slot, i, it) })
            return if (stack != null) display.withIconographicCompat(stack) else display
        }

        display(icon(HELMET_SMALL, 0))
        display(icon(CHESTPLATE_SMALL, 1))
        display(icon(LEGGINGS_SMALL, 2))
        display(icon(BOOTS_SMALL, 3))
    }.withPadding(2)

    private fun getWholeTooltip(slot: WardrobeSlot, width: Int, height: Int) = DisplayFactory.vertical(spacing = 1) {
        val boxHeight = height / 4
        slot.slots.forEachIndexed { index, stack ->
            display(
                Displays.empty(width, boxHeight)
                    .withTooltip(getTooltipLines(slot, index, stack))
                    .withIconographicCompat(stack),
            )
        }
    }.withPadding(2)

    private fun getTooltipLines(slot: WardrobeSlot, index: Int, stack: ItemStack): List<Component>? {
        if (stack.isEmpty) return null

        val key = slot.id to index
        val cached = tooltipCache[key]
        if (cached != null && ItemStack.matches(cached.stack, stack)) return cached.lines

        return stack.getTooltipLines().also { tooltipCache[key] = CachedItemTooltip(stack.copy(), it) }
    }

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
        .withCallback(callback)
        .let(::widget)

    enum class WardrobeTooltipType : Translatable {
        @Suppress("unused")
        NONE,
        MINIMAL,
        WHOLE,
        ;

        override fun getTranslationKey(): String = "${WardrobeConfig.baseTranslation}.tooltip_type.${name.lowercase()}"
    }
}

private data class CachedItemTooltip(val stack: ItemStack, val lines: List<Component>)

private data class WardrobePlayerRender(
    val state: EntityRenderState,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val scale: Float,
    val entityHeight: Float,
    val pitchRotation: Float,
)

private data class WardrobePlayerBatchState(
    val players: List<WardrobePlayerRender>,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    private val scale: Float,
    private val scissor: ScreenRectangle,
) : OlympusPictureInPictureRenderState<WardrobePlayerBatchState> {

    override fun x0() = x
    override fun y0() = y
    override fun x1() = x + width
    override fun y1() = y + height
    override fun scale() = scale
    override fun scissorArea() = scissor
    override fun bounds(): ScreenRectangle? = PictureInPictureRenderState.getBounds(x0(), y0(), x1(), y1(), scissor)
    override fun getFactory(): Supplier<PictureInPictureRenderer<WardrobePlayerBatchState>> = Supplier { WardrobePlayerBatchRenderer() }
}

private class WardrobePlayerBatchRenderer : PictureInPictureRenderer<WardrobePlayerBatchState>() {

    private val reusableCamera = CameraRenderState()
    private val setupCamera = Quaternionf().rotateY(Mth.PI)

    private val reusableRotation = Quaternionf()
    private val setupRotation = Quaternionf().rotateZ(Mth.PI)

    override fun getRenderStateClass() = WardrobePlayerBatchState::class.java

    override fun renderToTexture(state: WardrobePlayerBatchState, pose: PoseStack, collector: SubmitNodeCollector) {
        val dispatcher = McClient.self.entityRenderDispatcher
        McClient.self.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI)

        val outerScale = state.scale()
        for (player in state.players) {
            pose.pushPose()
            val cellX = player.x - state.x + player.width / 2f - state.width / 2f
            val verticalGap = state.height - (player.y - state.y) - player.height
            pose.translate(
                cellX / outerScale,
                -verticalGap / outerScale - player.height / 2f / player.scale + player.entityHeight / 2f,
                0f,
            )

            setupRotation.rotateX(player.pitchRotation, reusableRotation)
            //? if >= 26.3 {
            pose.rotate(reusableRotation)
            //? } else
            //pose.mulPose(reusableRotation)

            player.state.lightCoords = 15728880
            setupCamera.rotateX(player.pitchRotation, reusableCamera.orientation)

            dispatcher.submit(player.state, reusableCamera, 0.0, 0.0, 0.0, pose, collector)
            pose.popPose()
        }
    }

    override fun getTextureLabel() = "skycubed_wardrobe_players"
}
