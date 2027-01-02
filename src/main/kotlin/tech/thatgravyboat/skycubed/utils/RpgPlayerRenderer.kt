package tech.thatgravyboat.skycubed.utils

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.platform.Lighting
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.renderpearl.api.textures.GpuTextureView
import earth.terrarium.olympus.client.pipelines.pips.OlympusPictureInPictureRenderState
import me.owdding.ktmodules.Module
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.state.gui.BlitRenderState
import net.minecraft.client.renderer.state.gui.GuiRenderState
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.util.LightCoordsUtil
import net.minecraft.util.Mth
import net.minecraft.world.entity.Avatar
import net.minecraft.world.entity.EquipmentSlot
import org.joml.Matrix3x2f
import org.joml.Quaternionf
import org.joml.Vector3f
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skycubed.SkyCubed
import tech.thatgravyboat.skycubed.config.overlays.PlayerDisplay
import tech.thatgravyboat.skycubed.config.overlays.RpgOverlayConfig
import tech.thatgravyboat.skycubed.features.overlays.rpg.RpgOverlayPositionHandler
import java.util.concurrent.CompletableFuture
import java.util.function.Supplier

//? if >= 26.4
import net.minecraft.client.gui.GuiPipeline
//~ if >= 26.3 '.blaze3d.' -> '.renderpearl.api.'
import com.mojang.renderpearl.api.textures.GpuSampler


class RpgPlayerRenderer : PictureInPictureRenderer<RpgPlayerRenderer.State>() {

    private var prevTextureView: GpuTextureView? = null
    private var sampler: GpuSampler? = null

    override fun getRenderStateClass(): Class<State> = State::class.java

    override fun renderToTexture(state: State, stack: PoseStack, submitNodeCollector: SubmitNodeCollector) {
        //? if >= 26.3 {
        this.prevTextureView = this.textureView
        //?} else {
        /*this.prevTextureView = RenderSystem.outputColorTextureOverride // Internally before this method is called, the texture is set to the output color texture.
        *///?}

        this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)

        val dispatcher = McClient.self.entityRenderDispatcher
        val renderer = McClient.self.gameRenderer

        renderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI)
        stack.translate(state.translation.x, state.translation.y, state.translation.z)
        //~ if >= 26.3 '.mulPose' -> '.rotate'
        stack.rotate(state.rotation)
        val cameraState = CameraRenderState()

        if (state.cameraAngle != null) {
            val rotation = state.cameraAngle.conjugate(Quaternionf()).rotateY(Mth.PI)
            cameraState.orientation = rotation
        }
        state.state.lightCoords = LightCoordsUtil.FULL_BRIGHT
        dispatcher.submit(state.state, cameraState, 0.0, 0.0, 0.0, stack, submitNodeCollector)
    }

    override fun blitTexture(state: State, gui: GuiRenderState) {
        val mask = McClient.self.textureManager.getTexture(SkyCubed.id("textures/gui/sprites/rpg/mask.png"))

        gui.addBlitToCurrentLayer(
            BlitRenderState(
                pipeline,
                //~ if >= 26.4 'mask.textureView,' -> 'mask.textureView(),', 'mask.sampler' -> 'mask.sampler()'
                TextureSetup.doubleTexture(this.prevTextureView!!, this.sampler!!, mask.textureView(), mask.sampler()),
                state.pose(),
                state.x0(), state.y0(), state.x1(), state.y1(),
                0.0F, 1.0F, 1.0F, 0.0F,
                -1, state.scissorArea(), null,
            ),
        )
    }

    override fun getTextureLabel(): String = "rpg_player_pip"

    data class State(
        val state: EntityRenderState,
        val translation: Vector3f, val rotation: Quaternionf, val cameraAngle: Quaternionf?,
        val x0: Int, val y0: Int, val x1: Int, val y1: Int,
        val scale: Float,
        val scissor: ScreenRectangle?, val bounds: ScreenRectangle?,
        val pose: Matrix3x2f,
    ) : OlympusPictureInPictureRenderState<State> {

        override fun getFactory(): Supplier<PictureInPictureRenderer<State>> = Supplier { RpgPlayerRenderer() }

        override fun x0(): Int = x0
        override fun x1(): Int = x1
        override fun y0(): Int = y0
        override fun y1(): Int = y1
        override fun scale(): Float = scale
        override fun scissorArea(): ScreenRectangle? = scissor
        override fun bounds(): ScreenRectangle? = bounds
        override fun pose(): Matrix3x2f = pose

        override fun hashCode(): Int {
            return State::class.java.hashCode()
        }

        override fun equals(other: Any?): Boolean {
            return other is State
        }
    }

    @Module
    companion object {
        //? if >= 26.4 {
        private val pipeline = GuiPipeline.of {
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
                .withVertexShader("core/position_tex_color")
                .withLocation(SkyCubed.id("pipeline/gui_rpg_player"))
                .withFragmentShader(SkyCubed.id("rpg_player"))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1) // SAMPLER0 is alr included in above
                .build()
        }
        //?} elif 26.3 {
        /*private val pipeline = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                .withLocation(SkyCubed.id("pipeline/gui_rpg_player"))
                .withFragmentShader(SkyCubed.id("rpg_player"))
                .withBindGroupLayout(BindGroupLayouts.SAMPLER1) // SAMPLER0 is alr included in above
                .build()
        )
        *///?} else {
        /*private val pipeline = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(SkyCubed.id("pipeline/gui_rpg_player"))
            .withFragmentShader(SkyCubed.id("rpg_player"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER1) // SAMPLER0 is alr included in above
            .build()
        *///?}

        // Height of the player, bc we cant use boundingbox (sneaking my beloved)
        private const val PLAYER_HEIGHT = 1.8f


        @Suppress("UNCHECKED_CAST")
        fun createNewState(entity: AbstractClientPlayer): EntityRenderState {
            val playerOptions = RpgOverlayPositionHandler.positions.player

            val armor = if (RpgOverlayConfig.playerDisplay == PlayerDisplay.ARMORED) {
                listOf(
                    entity.getItemBySlot(EquipmentSlot.HEAD).copy(),
                    entity.getItemBySlot(EquipmentSlot.CHEST).copy(),
                    entity.getItemBySlot(EquipmentSlot.LEGS).copy(),
                    entity.getItemBySlot(EquipmentSlot.FEET).copy(),
                )
            } else {
                emptyList()
            }


            val fakeplayer = DisplayEntityPlayer(CompletableFuture.completedFuture(entity.skin), armor, false)
            fakeplayer.id = -2
            val renderer = McClient.self.entityRenderDispatcher.getRenderer(fakeplayer) as EntityRenderer<Avatar, AvatarRenderState>
            val state = renderer.createRenderState()
            renderer.extractRenderState(fakeplayer as Avatar, state, 1f)

            state.x = 0.0
            state.y = 0.0
            state.z = 0.0
            state.isVisuallySwimming = false
            //~ if >= 26.3 '.attackTime' -> '.swingAnimation'
            state.swingAnimation = 0f
            state.walkAnimationPos = 0f
            state.walkAnimationSpeed = 0f
            state.wornHeadAnimationPos = 0f
            state.ageInTicks = 0f
            state.yRot = 0f
            if (playerOptions != null) {
                state.bodyRot = 180f + playerOptions.xRot
                state.xRot = playerOptions.yRot
            }
            state.isCrouching = false

            return state
        }

        fun draw(
            graphics: GuiGraphicsExtractor,
            entity: AbstractClientPlayer,
            x: Int, y: Int, width: Int, height: Int, scale: Float,
        ) {
            graphics.nextStratum()

            val centerY = height / 2f

            val baseRotation = Quaternionf().rotateZ(Math.PI.toFloat())
            val tiltRotation = Quaternionf()

            baseRotation.mul(tiltRotation)
            val entityScale = entity.scale
            val scaledSize = scale / entityScale
            val positionOffset = Vector3f(0.1f, (-centerY / scaledSize) + PLAYER_HEIGHT * entityScale * 0.8f, 0.0f)

            val state = State(
                createNewState(entity),
                positionOffset, baseRotation, tiltRotation,
                x, y, x + width, y + height,
                scale,
                graphics.scissorStack.peek(),
                PictureInPictureRenderState.getBounds(x, y, x + width, y + height, graphics.scissorStack.peek()),
                Matrix3x2f(graphics.pose()),
            )
            graphics.guiRenderState.addPicturesInPictureState(state)
        }
    }
}
