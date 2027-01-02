package tech.thatgravyboat.skycubed.features.map.texture

import com.mojang.blaze3d.platform.NativeImage
import com.mojang.serialization.Codec
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skycubed.features.map.texture.DownloadedAsset.runDownload
import java.io.File
import java.io.FileInputStream
import net.minecraft.client.renderer.texture.MipmapStrategy
import net.minecraft.client.renderer.texture.TextureContents
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection

//? if >=26.4 {
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.client.renderer.texture.TextureProvider2d
//? } else {
/*import net.minecraft.client.renderer.texture.DynamicTexture
*///?}

class MapImage(private val url: String) {

    private val id: String = DownloadedAsset.getUrlHash(url)
    private val location: Identifier = Identifier.fromNamespaceAndPath("skycubed_map", this.id)
    private val file: File = FabricLoader.getInstance().configDir.resolve("skycubed").resolve("map").resolve(this.id).toFile()

    private var uploaded: Boolean = false
    private var image: NativeImage? = null

    private fun loadFromFile() {
        this.image = this.file.takeIf { it.isFile }?.runCatching { NativeImage.read(FileInputStream(this)) }?.getOrNull()
        //~ if >=26.4 'register(this.location, DynamicTexture({ "Map $url" }, image))' -> 'registerProvider(this.location, MapTextureProvider(image))'
        this.image?.let { image -> McClient.self.textureManager.registerProvider(this.location, MapTextureProvider(image)) }
    }

    private fun loadDefaultTexture() {
        val default = NativeImage(16, 16, false)
        for (i in 0 until default.width) {
            for (j in 0 until default.height) {
                default.setPixel(i, j, 0)
            }
        }
        //~ if >=26.4 'register(this.location, DynamicTexture({ "Map Default $url" }, default))' -> 'registerProvider(this.location, MapTextureProvider(default))'
        McClient.self.textureManager.registerProvider(this.location, MapTextureProvider(default))
    }

    fun getId(): Identifier {
        if (!this.uploaded) {
            this.loadDefaultTexture()
            this.loadFromFile()

            if (this.image == null) {
                runDownload(this.url, this.file, this::loadFromFile)
            }
            this.uploaded = true
        }
        return this.location
    }

    companion object {

        val CODEC: Codec<MapImage> = Codec.STRING.xmap(::MapImage, MapImage::url)
    }
}

//? if >= 26.4 {
//TODO:(ALEX) idk how to properly do this
class MapTextureProvider(val image: NativeImage) : TextureProvider2d() {
    override fun prepareState(resourceManager: ResourceManager?, identifier: Identifier?): TextureContents {
        return TextureContents(image.mappedCopy { it }, TextureMetadataSection(true, true, MipmapStrategy.MEAN, 0f))
    }
}
//?}
