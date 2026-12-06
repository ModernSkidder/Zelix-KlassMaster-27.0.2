package com.zelix.klassmaster.ui.component;

import java.awt.*;
import java.util.StringTokenizer;
import java.util.Vector;

public class MultiLineLabelCanvas extends Canvas {
    private static final String WORD_DELIMITERS = " \n\r";
    public static int lineSpacing = 1;
    public boolean linesWrapped;
    public Vector lines;
    public String text = "Zelix KlassMaster could not find the class java.lang.Object. Please select the archive file that contains the Java bootstrap classes that you wish Zelix KlassMaster to use.";
    public int wrapWidth = 250;
    public FontMetrics fontMetrics;
    public int ascent;
    public int descent;

    public MultiLineLabelCanvas(Font font) {
        this.setFont(font);
        this.fontMetrics = this.getFontMetrics(this.getFont());
        this.ascent = this.fontMetrics.getAscent();
        this.descent = this.fontMetrics.getDescent();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        this.linesWrapped = false;
    }

    @Override
    public synchronized void setBounds(int value, int value2, int bc, int bd) {
        super.setBounds(value, value2, bc, bd);
        this.wrapWidth = this.getSize().width;
    }

    public int getTextHeight() {
        if (!this.linesWrapped) {
            this.wrapLines();
        }

        int value;
        if (this.lines == null) {
            value = 0;
        } else {
            value = this.lines.size() * (this.ascent + this.descent + lineSpacing);
        }

        return value;
    }

    @Override
    public Dimension getPreferredSize() {
        return this.getMinimumSize();
    }

    @Override
    public void update(Graphics graphics) {
        this.paint(graphics);
    }

    public void wrapLines() {
        this.lines = new Vector();
        StringTokenizer stringTokenizer = new StringTokenizer(this.text, WORD_DELIMITERS, true);
        StringBuffer stringBuffer = new StringBuffer();
        int index = 0;
        int count = stringTokenizer.countTokens();

        for (int i = 0; i < count; i++) {
            label31:
            {
                String text2 = stringTokenizer.nextToken();
                Vector vector;
                if (!text2.equals("\n")) {
                    if (!text2.equals("\r")) {
                        int bd = this.fontMetrics.stringWidth(text2);
                        index += bd;
                        if (index <= this.wrapWidth) {
                            stringBuffer.append(text2);
                        } else {
                            this.lines.addElement(stringBuffer.toString());
                            stringBuffer = new StringBuffer();
                            if (!text2.equals(" ")) {
                                stringBuffer.append(text2);
                                index = bd;
                            } else {
                                index = 0;
                            }
                        }
                        break label31;
                    }

                    vector = this.lines;
                } else {
                    vector = this.lines;
                }

                vector.addElement(stringBuffer.toString());
                stringBuffer = new StringBuffer();
                index = 0;
            }

            if (i == count - 1) {
                this.lines.addElement(stringBuffer.toString());
                this.linesWrapped = true;
            } else {
                this.linesWrapped = true;
            }
        }
    }

    @Override
    public void validate() {
        super.validate();
        this.repaint();
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(this.wrapWidth, this.getTextHeight());
    }

    @Override
    public void paint(Graphics graphics) {
        if (!this.linesWrapped) {
            this.wrapLines();
        }

        Dimension dimension = this.getSize();
        int bc = dimension.height;
        int bd = dimension.width;
        graphics.clearRect(0, 0, bd, bc);
        int ascent = this.ascent;
        int index = 0;
        int bf = 0;

        for (Vector vector = this.lines; bf < vector.size(); vector = this.lines) {
            String text2 = (String) this.lines.elementAt(index);
            int be = ascent;
            graphics.drawString(text2, 0, be);
            ascent += this.ascent + this.descent + lineSpacing;
            bf = ++index;
        }
    }
}
