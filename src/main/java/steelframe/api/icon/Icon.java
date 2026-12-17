package steelframe.api.icon;

//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import steelframe.api.Steelframe;

/**
 * An icon: a texture drawn at its native size (or whole multiples), never smoothed. Library icons are in
 * {@link Icons}; a mod makes its own with {@link #mod}, to show a picture inside its interface or to put it on a
 * button or tab.
 *
 * @param texture the full texture location, such as {@code mymod:textures/gui/icons/fuel.png}
 * @param width   width of the texture file and of the icon, in pixels
 * @param height  height of the texture file and of the icon, in pixels
 */
//? if >=26.1 {
public record Icon(Identifier texture, int width, int height) {
//?} else {
/*public record Icon(ResourceLocation texture, int width, int height) {
*///?}

    /**
     * A mod's own icon or picture. It is drawn with its own colors (no tint unless a widget is disabled).
     *
     * @param modId  the mod's id (the texture namespace)
     * @param path   the path inside the mod's assets, such as {@code textures/gui/icons/fuel.png}
     * @param width  width of the file in pixels
     * @param height height of the file in pixels
     * @return the icon
     */
    public static Icon mod(String modId, String path, int width, int height) {
        //? if >=26.1 {
        return new Icon(Identifier.fromNamespaceAndPath(modId, path), width, height);
        //?} else {
        /*return new Icon(ResourceLocation.fromNamespaceAndPath(modId, path), width, height);
        *///?}
    }

    /** Whether this icon is one of the library's own (white, meant to be tinted). */
    public boolean library() {
        return texture.getNamespace().equals(Steelframe.MOD_ID);
    }

    /** This icon protected from resource packs and recoloring mods (see {@link Steelframe#protectTextures}). */
    public Icon protect() {
        Steelframe.protectTextures(texture);
        return this;
    }
}
