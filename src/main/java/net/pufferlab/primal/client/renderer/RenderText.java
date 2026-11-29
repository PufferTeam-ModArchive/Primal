package net.pufferlab.primal.client.renderer;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.pufferlab.primal.Primal;
import net.pufferlab.primal.client.helper.VertexModifier;
import net.pufferlab.primal.utils.*;

import org.joml.Vector2i;
import org.lwjgl.opengl.GL11;

public class RenderText {

    public GuiScreen guiScreen;

    public RenderText(GuiScreen gui) {
        this.guiScreen = gui;
    }

    public static final MetaMap.Byte6<String, TextLine[]> stringLineMap = new MetaMap.Byte6<>();

    public int drawLinedString(float scale, String text, int x, int y, int maxLineX, int maxLineY, int offsetLineX,
        int offsetLineY, int color, boolean shadow, VertexModifier modifier) {
        offsetLineX = Mth.floor(offsetLineX);
        offsetLineY = Mth.floor(offsetLineY * scale);
        TextLine[] array = stringLineMap.get(text, maxLineX, maxLineY, offsetLineX, offsetLineY);
        if (array != null) {
            return drawLinedString(scale, array, x, y, color, shadow, modifier);
        }
        String text2 = text.replace("\\n", " \n ");
        String text3 = text2.replace("[image=", " \n [image=")
            .replace(".png]", ".png] ");
        String[] textSplit = text3.split(" ");
        int offsetX = 0;
        float charactersLength = 0;
        int offsetY = 0;
        int indexStart = 0;
        StringBuilder builder = new StringBuilder();
        List<TextLine> builderRender = new ArrayList<>();
        for (int i = 0; i < textSplit.length; i++) {
            String word = textSplit[i];
            boolean newLine;
            float wordWidth = 1.0F;
            if (!word.equals("\n")) {
                wordWidth = getStringWidth(word) * scale;
                charactersLength += wordWidth;
                newLine = false;
            } else {
                newLine = true;
            }
            if (word.startsWith("[image=") && word.endsWith(".png]")) {
                String image = word.substring(7, word.length() - 1);
                ImageLine line = new ImageLine(this, offsetY, offsetX, maxLineX, image);
                builderRender.add(line);
                if (offsetY + line.height >= maxLineY) {
                    offsetY = 0;
                    offsetX += offsetLineX;
                    line.yOffset = offsetY;
                    line.xOffset = offsetX;
                }
                offsetY += line.height + offsetLineY;
                indexStart = i + 1;
                charactersLength = 0;
                continue;
            }
            if (offsetY >= maxLineY) {
                offsetY = 0;
                offsetX += offsetLineX;
            }
            if (charactersLength >= maxLineX || newLine) {
                builder.setLength(0);
                for (int j = indexStart; j < i; j++) {
                    if (!textSplit[j].equals("\n")) {
                        builder.append(textSplit[j])
                            .append(" ");
                    }
                }
                TextLine line = new StringTextLine(builder.toString(), this, offsetY, offsetX);
                builderRender.add(line);
                charactersLength = wordWidth;
                indexStart = i;
                offsetY += offsetLineY;
            }
        }
        builder.setLength(0);
        for (int j = indexStart; j < textSplit.length; j++) {
            if (!textSplit[j].equals("\n")) {
                builder.append(textSplit[j])
                    .append(" ");
            }
        }
        builderRender.add(new StringTextLine(builder.toString(), this, offsetY, offsetX));
        array = builderRender.toArray(new TextLine[0]);
        stringLineMap.put(text, maxLineX, maxLineY, offsetLineX, offsetLineY, array);
        drawLinedString(scale, array, x, y, color, shadow, modifier);
        return 0;
    }

    public static class TextLine {

        public RenderText renderText;
        public int yOffset;
        public int xOffset;

        public TextLine(RenderText renderText, int yOffset, int xOffset) {
            this.renderText = renderText;
            this.yOffset = yOffset;
            this.xOffset = xOffset;
        }

        public void render(int x, int y, int color, boolean shadow, VertexModifier modifier) {}

        public boolean scale() {
            return true;
        }
    }

    public static class StringTextLine extends TextLine {

        public String string;

        public StringTextLine(String string, RenderText renderText, int yOffset, int xOffset) {
            super(renderText, yOffset, xOffset);
            this.string = string;
        }

        @Override
        public void render(int x, int y, int color, boolean shadow, VertexModifier modifier) {
            renderText.drawString(string, x, y, color, shadow, modifier);
        }
    }

    public static class ImageLine extends TextLine {

        public ResourceLocation resourceLocation;
        public int textureX;
        public int textureY;
        public int width;
        public int height;
        public float f;
        public float f1;
        public float zLevel;

        public ImageLine(RenderText renderText, int yOffset, int xOffset, int maxLineX, String image) {
            this(
                renderText,
                yOffset,
                xOffset,
                maxLineX,
                new ResourceLocation(Primal.MODID, "textures/gui/container/images/" + image.toLowerCase()));
        }

        public ImageLine(RenderText renderText, int yOffset, int xOffset, int maxLineX,
            ResourceLocation imageLocation) {
            super(renderText, yOffset, xOffset);
            Vector2i dimension = IOUtils.getImageResolution(imageLocation);
            this.resourceLocation = imageLocation;
            this.width = dimension.x;
            this.height = dimension.y;
            if (dimension.x > maxLineX) {
                float factor = (float) maxLineX / (float) dimension.x;
                this.width = maxLineX;
                this.height = Mth.floor(this.height * factor);
            }
            this.textureX = 0;
            this.textureY = 0;
            this.f = 1.0F / this.width;
            this.f1 = 1.0F / this.height;
            this.zLevel = renderText.guiScreen.zLevel;
        }

        @Override
        public void render(int x, int y, int color, boolean shadow, VertexModifier modifier) {
            this.renderText.guiScreen.mc.getTextureManager()
                .bindTexture(resourceLocation);
            drawTexturedModalRect(x, y);
        }

        public void drawTexturedModalRect(float x, float y) {
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(
                (double) (x + 0),
                (double) (y + height),
                (double) this.zLevel,
                (double) ((float) (textureX + 0) * f),
                (double) ((float) (textureY + height) * f1));
            tessellator.addVertexWithUV(
                (double) (x + width),
                (double) (y + height),
                (double) this.zLevel,
                (double) ((float) (textureX + width) * f),
                (double) ((float) (textureY + height) * f1));
            tessellator.addVertexWithUV(
                (double) (x + width),
                (double) (y + 0),
                (double) this.zLevel,
                (double) ((float) (textureX + width) * f),
                (double) ((float) (textureY + 0) * f1));
            tessellator.addVertexWithUV(
                (double) (x + 0),
                (double) (y + 0),
                (double) this.zLevel,
                (double) ((float) (textureX + 0) * f),
                (double) ((float) (textureY + 0) * f1));
            tessellator.draw();
        }

        @Override
        public boolean scale() {
            return false;
        }
    }

    public int drawLinedString(float scale, TextLine[] text, int x, int y, int color, boolean shadow,
        VertexModifier modifier) {
        for (int i = 0; i < text.length; i++) {
            TextLine line = text[i];
            GL11.glPushMatrix();
            GL11.glTranslatef(x + line.xOffset, y + line.yOffset, 0);
            if (line.scale()) {
                GL11.glScalef(scale, scale, 1.0F);
            }

            line.render(0, 0, color, shadow, modifier);

            GL11.glPopMatrix();
        }
        return 0;
    }

    public int drawStringWithShadow(String text, int x, int y, int color, VertexModifier modifier) {
        return drawString(text, x, y, color, true, modifier);
    }

    public int drawString(String text, int x, int y, int color, boolean shadow, VertexModifier modifier) {
        float r = HashUtils.getR(color);
        float g = HashUtils.getG(color);
        float b = HashUtils.getB(color);
        if (modifier != null) {
            r = modifier.getR(r);
            g = modifier.getG(g);
            b = modifier.getB(b);
        }
        int newColor = HashUtils.getRGB(r, g, b);
        return drawString(text, x, y, newColor, shadow);
    }

    public int drawString(String text, int x, int y, int color, boolean shadow) {
        return guiScreen.fontRendererObj.drawString(text, x, y, color, shadow);
    }

    public int getStringWidth(String string) {
        return guiScreen.fontRendererObj.getStringWidth(string);
    }
}
