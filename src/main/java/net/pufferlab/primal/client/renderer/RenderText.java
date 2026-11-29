package net.pufferlab.primal.client.renderer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.pufferlab.primal.Primal;
import net.pufferlab.primal.client.helper.VertexModifier;
import net.pufferlab.primal.utils.HashUtils;
import net.pufferlab.primal.utils.Mth;

import org.lwjgl.opengl.GL11;

public class RenderText {

    public GuiScreen guiScreen;

    public RenderText(GuiScreen gui) {
        this.guiScreen = gui;
    }

    public static final Map<String, TextLine[]> stringLineMap = new HashMap<>();

    public int drawLinedString(float scale, String text, int x, int y, int maxLineX, int maxLineY, int offsetLineX,
        int offsetLineY, int color, boolean shadow, VertexModifier modifier) {
        offsetLineX = Mth.floor(offsetLineX);
        offsetLineY = Mth.floor(offsetLineY * scale);
        String key = text + ":" + maxLineX + ":" + maxLineY + ":" + offsetLineX + ":" + offsetLineY;
        TextLine[] array = stringLineMap.get(key);
        if (array != null) {
            return drawLinedString(scale, array, x, y, color, shadow, modifier);
        }
        String text2 = text.replace("\\n", " \n ");
        String[] textSplit = text2.split(" ");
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
                Primal.debugLog(word + ":" + wordWidth);
                charactersLength += wordWidth;
                newLine = false;
                Primal.debugLog(charactersLength);
            } else {
                newLine = true;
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
        stringLineMap.put(key, array);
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

    public int drawLinedString(float scale, TextLine[] text, int x, int y, int color, boolean shadow,
        VertexModifier modifier) {
        for (int i = 0; i < text.length; i++) {
            TextLine line = text[i];
            GL11.glPushMatrix();
            GL11.glTranslatef(x + line.xOffset, y + line.yOffset, 0);
            GL11.glScalef(scale, scale, 1.0F);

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
