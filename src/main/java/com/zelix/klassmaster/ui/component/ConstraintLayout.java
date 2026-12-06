package com.zelix.klassmaster.ui.component;

import com.zelix.klassmaster.util.ZKMUtils;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.StringTokenizer;

public class ConstraintLayout implements LayoutManager2, LayoutConstraintMarker {
    public static final String lineSeparator;
    private static int[] controlFlags;

    static {
        setControlFlags();
        lineSeparator = ZKMUtils.LINE_SEPARATOR;
    }

    public Integer defaultBottomPad;
    public Integer layoutHeight;
    public String[] constraintLines;
    public boolean layoutSizesResolved;
    public Integer minHeight;
    public Map variables;
    public boolean resolving;
    public boolean resolvePassStarted;
    public Integer layoutWidth;
    public Integer defaultRightPad;
    public Integer minWidth;
    public Map componentsByName = ZKMUtils.createHashMap();
    public Map specsByComponent = ZKMUtils.createHashMap();
    public LayoutExpression[] layoutSizeExpressions = new LayoutExpression[4];
    public Container container;

    public ConstraintLayout(Container container1) {
        this.container = container1;
    }

    public static String getPropertyName(int value) {
        switch (value) {
            case 0:
                return "width";
            case 1:
                return "height";
            case 2:
                return "top";
            case 3:
                return "left";
            case 4:
                return "bottom";
            case 5:
                return "right";
            case 6:
                return "centerX";
            case 7:
                return "centerY";
            case 8:
                return "minWidth";
            case 9:
                return "minHeight";
            case 10:
                return "defaultWidth";
            case 11:
                return "defaultHeight";
            default:
                return null;
        }
    }

    public static void setControlFlags() {
        controlFlags = null;
    }

    public static int getPropertyIndex(String text) {
        if (text.equals("width")) {
            return 0;
        } else if (text.equals("height")) {
            return 1;
        } else if (text.equals("top")) {
            return 2;
        } else if (text.equals("bottom")) {
            return 4;
        } else if (text.equals("left")) {
            return 3;
        } else if (text.equals("right")) {
            return 5;
        } else if (text.equals("centerX")) {
            return 6;
        } else if (text.equals("centerY")) {
            return 7;
        } else if (text.equals("minWidth")) {
            return 8;
        } else if (text.equals("minHeight")) {
            return 9;
        } else if (text.equals("defaultWidth")) {
            return 10;
        } else {
            return text.equals("defaultHeight") ? 11 : -1;
        }
    }

    public static int[] getControlFlags() {
        return controlFlags;
    }

    @Override
    public void removeLayoutComponent(Component component) {
        synchronized (component.getTreeLock()) {
            LayoutComponentSpec layoutComponentSpec = (LayoutComponentSpec) this.specsByComponent.remove(component);
            if (layoutComponentSpec != null) {
                this.componentsByName.remove(layoutComponentSpec.getComponentName());
            }
        }
    }

    public void setConstraints(String[] strings) {
        this.constraintLines = strings;
        this.variables = ZKMUtils.createHashMap();
        this.layoutWidth = null;
        this.layoutHeight = null;
        this.minWidth = null;
        this.minHeight = null;
        this.defaultRightPad = null;
        this.defaultBottomPad = null;
        int index = 0;
        int bg = 0;

        for (String[] strings2 = this.constraintLines; bg < strings2.length; strings2 = this.constraintLines) {
            StringTokenizer stringTokenizer = new StringTokenizer(this.constraintLines[index], "=");
            int count = stringTokenizer.countTokens();
            String[] strings1 = new String[count];

            for (int i = 0; i < count; i++) {
                strings1[i] = stringTokenizer.nextToken().trim();
            }

            String text = strings1[count - 1];

            for (int i = 0; i < count - 1; i++) {
                String text2 = strings1[i];
                int be = text2.indexOf(".");
                if (be == -1) {
                    this.variables.put(text2, new LayoutExpression(this, text));
                } else {
                    if (be == text2.length() - 1 || text2.lastIndexOf(".") != be) {
                        this.reportError("Property '" + text2 + "' is invalid. : '" + this.constraintLines[index] + "'");
                    }

                    String text3 = text2.substring(0, be).trim();
                    String text4 = text2.substring(be + 1).trim();
                    if (text3.equals("container")) {
                        this.setContainerProperty(text4, text);
                    } else if (text3.equals("layout")) {
                        this.setLayoutProperty(text4, text);
                    } else {
                        Component component = (Component) this.componentsByName.get(text3);
                        ((LayoutComponentSpec) this.specsByComponent.get(component)).setProperty(text4, text);
                    }
                }
            }

            bg = ++index;
        }

        for (int i = 0; i < this.layoutSizeExpressions.length; i++) {
            if (this.layoutSizeExpressions[i] != null) {
                this.layoutSizeExpressions[i].prepare();
            }
        }

        Iterator iterator = this.specsByComponent.values().iterator();

        while (iterator.hasNext()) {
            LayoutComponentSpec layoutComponentSpec = (LayoutComponentSpec) iterator.next();
            layoutComponentSpec.validateExpressions();
        }
    }

    @Override
    public void addLayoutComponent(String text, Component layoutComponentSpec) {
        synchronized (layoutComponentSpec.getTreeLock()) {
            Component component = ((java.awt.Component) (this.componentsByName.put(text, layoutComponentSpec)));
            Map map1;
            if (component != null) {
                this.reportError("Multiple components with the name '" + text + "': " + component + " : " + layoutComponentSpec);
                map1 = this.specsByComponent;
            } else {
                map1 = this.specsByComponent;
            }

            map1.put(layoutComponentSpec, new LayoutComponentSpec(text, layoutComponentSpec, this));
        }
    }

    @Override
    public void addLayoutComponent(Component layoutComponentSpec, Object context) {
        synchronized (layoutComponentSpec.getTreeLock()) {
            if (!(context instanceof String)) {
                throw new IllegalArgumentException("'addLayoutComponent' constraint must be a name String");
            }

            String text = (String) context;
            Component component = ((java.awt.Component) (this.componentsByName.put(text, layoutComponentSpec)));
            Map map1;
            if (component != null) {
                this.reportError("Multiple components with the name '" + text + "': " + component + " : " + layoutComponentSpec);
                map1 = this.specsByComponent;
            } else {
                map1 = this.specsByComponent;
            }

            map1.put(layoutComponentSpec, new LayoutComponentSpec(text, layoutComponentSpec, this));
        }
    }

    public String setContainerProperty(String text, String number) {
        int value;
        try {
            value = Integer.parseInt(number);
        } catch (NumberFormatException numberFormatException) {
            return "Only an integer can be assigned to 'container." + text + "'";
        }

        if (text.equals("defaultRightPad")) {
            this.defaultRightPad = value;
        } else {
            if (!text.equals("defaultBottomPad")) {
                return "Property '" + text + "' is not valid for the '" + "container" + "' object.";
            }

            this.defaultBottomPad = value;
        }

        return null;
    }

    @Override
    public float getLayoutAlignmentY(Container container1) {
        return 0.5F;
    }

    public LayoutExpression getVariable(Object context) {
        return (LayoutExpression) this.variables.get(context);
    }

    public void resolveComponents(Container container1, ArrayList arrayList, boolean flag) {
        this.resolvePassStarted = true;
        this.resolving = true;
        Insets insets = container1.getInsets();
        int componentCount = container1.getComponentCount();

        for (int i = 0; i < componentCount; i++) {
            arrayList.add(container1.getComponent(i));
        }

        boolean flag2 = true;

        while (flag2) {
            flag2 = false;
            ArrayList arrayList1 = ZKMUtils.copyArrayList(arrayList);

            for (int i = 0; i < arrayList1.size(); i++) {
                Component component = (Component) arrayList1.get(i);
                LayoutComponentSpec layoutComponentSpec = (LayoutComponentSpec) this.specsByComponent.get(component);
                if (layoutComponentSpec != null) {
                    if (layoutComponentSpec.resolve(flag)) {
                        flag2 = true;
                    }

                    if (layoutComponentSpec.areExpressionsResolved(flag) && layoutComponentSpec.isBoundsResolved()) {
                        arrayList.remove(component);
                        if (flag) {
                            Dimension dimension = layoutComponentSpec.getSize();
                            Point point = layoutComponentSpec.getLocation();
                            component.setBounds(point.x + insets.left, point.y + insets.top, dimension.width, dimension.height);
                        }
                    }
                } else {
                    arrayList.remove(component);
                }
            }
        }

        this.resolving = false;
    }

    public void parseConstraints(String text) {
        StringTokenizer stringTokenizer = new StringTokenizer(text, ";");
        String[] strings = new String[stringTokenizer.countTokens()];

        for (int i = 0; i < strings.length; i++) {
            strings[i] = stringTokenizer.nextToken().trim();
        }

        this.setConstraints(strings);
    }

    @Override
    public Dimension maximumLayoutSize(Container container1) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public void layoutContainer(Container container1) {
        synchronized (container1.getTreeLock()) {
            this.resolveLayoutSizes();
            if (this.constraintLines == null) {}

            this.resetComponentSpecs();
            ArrayList arrayList = new ArrayList(container1.getComponentCount());
            this.resolveComponents(container1, arrayList, true);
            if (arrayList.size() > 0) {
                StringBuffer stringBuffer = new StringBuffer();

                for (int i = 0; i < arrayList.size(); i++) {
                    LayoutComponentSpec layoutComponentSpec = (LayoutComponentSpec) this.specsByComponent.get(arrayList.get(i));
                    stringBuffer.append(lineSeparator + layoutComponentSpec.toDebugString());
                }

                this.reportError("Constraints could not be resolved: " + stringBuffer.toString());
            }
        }
    }

    public Dimension computeLayoutSize(Container container1, Integer integer, Integer integer1) {
        if (this.constraintLines == null) {}

        this.resetComponentSpecs();
        Insets insets = container1.getInsets();
        int value = -1;
        int value2 = -1;
        if (integer != null) {
            value = integer;
        }

        if (integer1 != null) {
            value2 = integer1;
        }

        int bj;
        if (value != -1) {
            if (value2 != -1) {
                return new Dimension(value + insets.left + insets.right, value2 + insets.top + insets.bottom);
            }

            bj = container1.getComponentCount();
        } else {
            bj = container1.getComponentCount();
        }

        int bc = bj;
        ArrayList arrayList = new ArrayList(bc);
        this.resolveComponents(container1, arrayList, false);

        boolean flag;
        do {
            flag = false;

            for (int i = 0; i < arrayList.size(); i++) {
                Component component = (Component) arrayList.get(i);
                LayoutComponentSpec layoutComponentSpec = (LayoutComponentSpec) this.specsByComponent.get(component);
                flag = layoutComponentSpec.resolvePreferredSize() ? true : flag;
            }
        } while (flag);

        int bg = 0;
        if (this.defaultRightPad != null) {
            bg = this.defaultRightPad;
        }

        int bh = 0;
        if (this.defaultBottomPad != null) {
            bh = this.defaultBottomPad;
        }

        int bi = 0;
        int be = 0;

        for (int i = 0; i < bc; i++) {
            Component component3 = container1.getComponent(i);
            LayoutComponentSpec layoutComponentSpec1 = (LayoutComponentSpec) this.specsByComponent.get(component3);
            if (!layoutComponentSpec1.isBoundsResolved()) {
                this.reportError("Constraints could not be resolved while determining preferred size. '" + layoutComponentSpec1 + "'");
            }

            Point point = layoutComponentSpec1.getBottomRight();
            point.x = point.x + Math.max(layoutComponentSpec1.getRightPad(), bg);
            point.y = point.y + Math.max(layoutComponentSpec1.getBottomPad(), bh);
            if (point.x > bi) {
                bi = point.x;
            }

            if (point.y > be) {
                be = point.y;
            }
        }

        if (value == -1) {
            value = bi;
        }

        if (value2 == -1) {
            value2 = be;
        }

        if (this.minWidth != null) {
            value = Math.max(value, this.minWidth);
        }

        if (this.minHeight != null) {
            value2 = Math.max(value2, this.minHeight);
        }

        return new Dimension(value + insets.left + insets.right, value2 + insets.top + insets.bottom);
    }

    @Override
    public float getLayoutAlignmentX(Container container1) {
        return 0.5F;
    }

    public String setLayoutProperty(String text, String number) {
        int value;
        try {
            value = Integer.parseInt(number);
        } catch (NumberFormatException numberFormatException) {
            if (text.equals("width")) {
                this.layoutSizeExpressions[0] = new LayoutExpression(this, number);
            } else if (text.equals("height")) {
                this.layoutSizeExpressions[1] = new LayoutExpression(this, number);
            } else if (text.equals("minWidth")) {
                this.layoutSizeExpressions[2] = new LayoutExpression(this, number);
            } else {
                if (!text.equals("minHeight")) {
                    return "Property '" + text + "' is not valid for the '" + "layout" + "' object.";
                }

                this.layoutSizeExpressions[3] = new LayoutExpression(this, number);
            }

            return null;
        }

        if (text.equals("width")) {
            this.layoutWidth = value;
        } else if (text.equals("height")) {
            this.layoutHeight = value;
        } else if (text.equals("minWidth")) {
            this.minWidth = value;
        } else {
            if (!text.equals("minHeight")) {
                return "Property '" + text + "' is not valid for the '" + "layout" + "' object.";
            }

            this.minHeight = value;
        }

        return null;
    }

    public String getVersion() {
        return "1.1";
    }

    public Dimension getAvailableSize() {
        Insets insets = this.container.getInsets();
        Dimension dimension = this.container.getSize();
        dimension.width = dimension.width - (insets.left + insets.left);
        dimension.height = dimension.height - (insets.top + insets.bottom);
        if (this.minWidth != null) {
            dimension.width = Math.max(dimension.width, this.minWidth);
        }

        if (this.minHeight != null) {
            dimension.height = Math.max(dimension.height, this.minHeight);
        }

        return dimension;
    }

    @Override
    public void invalidateLayout(Container container1) {
        this.resetComponentSpecs();
    }

    public int getContainerValue(int value) {
        Dimension dimension = this.getAvailableSize();
        switch (value) {
            case 0:
            case 5:
                return dimension.width;
            case 1:
            case 4:
                return dimension.height;
            case 2:
            case 3:
                return 0;
            case 6:
                return dimension.width / 2;
            case 7:
                return dimension.height / 2;
            default:
                this.reportError("'container." + getPropertyName(value) + "' is not a valid RHS property.");
                return -1;
        }
    }

    public LayoutComponentSpec getComponentSpec(String text) {
        Object context = this.componentsByName.get(text);
        Map map1;
        if (context == null) {
            this.reportError("Component '" + text + "' has not been added to the container.");
            map1 = this.specsByComponent;
        } else {
            map1 = this.specsByComponent;
        }

        return (LayoutComponentSpec) map1.get(context);
    }

    public void resolveLayoutSizes() {
        if (!this.layoutSizesResolved) {
            int index = 0;
            int index2 = index;

            for (LayoutExpression[] layoutExpressions = this.layoutSizeExpressions; index2 < layoutExpressions.length; layoutExpressions = this.layoutSizeExpressions) {
                if (this.layoutSizeExpressions[index] != null && this.layoutSizeExpressions[index].tryEvaluate(false)) {
                    switch (index) {
                        case 0:
                            this.layoutWidth = this.layoutSizeExpressions[index].getValue();
                            break;
                        case 1:
                            this.layoutHeight = this.layoutSizeExpressions[index].getValue();
                            break;
                        case 2:
                            this.minWidth = this.layoutSizeExpressions[index].getValue();
                            break;
                        case 3:
                            this.minHeight = this.layoutSizeExpressions[index].getValue();
                    }
                }

                index2 = ++index;
            }

            this.layoutSizesResolved = true;
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container container1) {
        synchronized (container1.getTreeLock()) {
            this.resolveLayoutSizes();
            return this.computeLayoutSize(container1, this.layoutWidth, this.layoutHeight);
        }
    }

    public void reportError(String text) {
        String text2 = "PowerLayout " + this.getVersion() + " ERROR: " + lineSeparator + text;
        System.err.println(lineSeparator + text2);
        System.exit(1);
        throw new RuntimeException(text2);
    }

    @Override
    public Dimension minimumLayoutSize(Container container1) {
        synchronized (container1.getTreeLock()) {
            this.resolveLayoutSizes();
            Integer integer = this.minWidth != null ? this.minWidth : this.layoutWidth;
            Integer integer1 = this.minHeight != null ? this.minHeight : this.layoutHeight;
            return this.computeLayoutSize(container1, integer, integer1);
        }
    }

    public void resetComponentSpecs() {
        Iterator iterator = this.specsByComponent.values().iterator();

        while (iterator.hasNext()) {
            ((LayoutComponentSpec) iterator.next()).reset();
        }

        this.resolvePassStarted = false;
    }
}
