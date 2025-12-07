package com.qseworks.ewi;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import com.motivewave.platform.sdk.common.Coordinate;
import com.motivewave.platform.sdk.common.DataContext;
import com.motivewave.platform.sdk.common.DataSeries;
import com.motivewave.platform.sdk.common.Defaults;
import com.motivewave.platform.sdk.common.Enums;
import com.motivewave.platform.sdk.common.Enums.Position;
import com.motivewave.platform.sdk.common.Inputs;
import com.motivewave.platform.sdk.common.MarkerInfo;
import com.motivewave.platform.sdk.common.PathInfo;
import com.motivewave.platform.sdk.common.SwingPoint;
import com.motivewave.platform.sdk.common.Util;
import com.motivewave.platform.sdk.common.desc.ColorDescriptor;
import com.motivewave.platform.sdk.common.desc.GuideDescriptor;
import com.motivewave.platform.sdk.common.desc.IndicatorDescriptor;
import com.motivewave.platform.sdk.common.desc.InputDescriptor;
import com.motivewave.platform.sdk.common.desc.IntegerDescriptor;
import com.motivewave.platform.sdk.common.desc.MAMethodDescriptor;
import com.motivewave.platform.sdk.common.desc.MarkerDescriptor;
import com.motivewave.platform.sdk.common.desc.PathDescriptor;
import com.motivewave.platform.sdk.common.desc.ShadeDescriptor;
import com.motivewave.platform.sdk.common.desc.SliderDescriptor;
import com.motivewave.platform.sdk.common.desc.ValueDescriptor;
import com.motivewave.platform.sdk.draw.Figure;
import com.motivewave.platform.sdk.draw.Label;
import com.motivewave.platform.sdk.draw.Line;
import com.motivewave.platform.sdk.draw.Marker;
import com.motivewave.platform.sdk.study.Study;
import com.motivewave.platform.sdk.study.StudyHeader;

/**
 * EWI RSI V-Patterns Study
 * 
 * Identifies RSI patterns from the EWI Trader's Classroom Collection:
 * - RSI V-Top (Bearish): Three swing highs forming a V pattern in RSI with price divergence
 * - RSI V-Bottom (Bullish): Three swing lows forming an inverted V pattern in RSI with price divergence
 * 
 * Based on patterns described in "A Potential New Category Of Patterns To Look For" 
 * from the Trader's Classroom Collection by Elliott Wave International.
 */
@StudyHeader(
    namespace = "com.qseworks",
    id = "EWI_RSI_PATTERNS",
    name = "EWI RSI V-Patterns",
    label = "EWI RSI V",
    desc = "Identifies RSI V-Top and V-Bottom reversal patterns with connecting lines",
    menu = "QseWorks",
    overlay = false,
    studyOverlay = true,
    signals = true,
    supportsBarUpdates = false,
    helpLink = "")
public class EWIRSIPatterns extends Study
{
    // Input Keys
    private static final String RSI_PERIOD = "rsiPeriod";
    private static final String RSI_METHOD = "rsiMethod";
    private static final String SWING_STRENGTH = "swingStrength";
    
    // Path Keys
    private static final String RSI_LINE = "rsiLine";
    private static final String VTOP_LINE = "vTopLine";
    private static final String VBOT_LINE = "vBotLine";
    
    // Indicator Keys
    private static final String RSI_IND = "rsiInd";
    
    // Marker Keys
    private static final String VTOP_MARKER = "vTopMarker";
    private static final String VBOT_MARKER = "vBotMarker";
    
    // Color Keys
    private static final String VTOP_COLOR = "vTopColor";
    private static final String VBOT_COLOR = "vBotColor";
    
    // Calculated Values
    enum Values { 
        RSI, RSI_UP, RSI_DOWN,
        // Pattern flags for data series
        V_TOP, V_BOTTOM
    }
    
    // Signals
    enum Signals { 
        V_TOP_BEARISH, V_BOTTOM_BULLISH 
    }

    @Override
    public void initialize(Defaults defaults)
    {
        var sd = createSD();
        
        // ===== GENERAL TAB =====
        var tab = sd.addTab("General");
        
        // RSI Settings
        var rsiGroup = tab.addGroup("RSI Settings");
        rsiGroup.addRow(new InputDescriptor(Inputs.INPUT, "RSI Input", Enums.BarInput.CLOSE));
        rsiGroup.addRow(new MAMethodDescriptor(RSI_METHOD, "RSI Method", Enums.MAMethod.SMMA));
        rsiGroup.addRow(new IntegerDescriptor(RSI_PERIOD, "RSI Period", 10, 2, 999, 1));
        
        // Pattern Detection Settings
        var patternGroup = tab.addGroup("Pattern Detection");
        patternGroup.addRow(new IntegerDescriptor(SWING_STRENGTH, "Swing Strength", 5, 1, 50, 1));
        
        // ===== DISPLAY TAB =====
        tab = sd.addTab("Display");
        
        // RSI Display
        var rsiDisplay = tab.addGroup("RSI Line");
        rsiDisplay.addRow(new PathDescriptor(RSI_LINE, "RSI Line", new Color(75, 150, 200), 1.5f, null, true, false, true));
        rsiDisplay.addRow(new IndicatorDescriptor(RSI_IND, "RSI Indicator", null, null, false, true, true));
        rsiDisplay.addRow(new ShadeDescriptor(Inputs.TOP_FILL, "Overbought Zone", Inputs.TOP_GUIDE, RSI_LINE, 
            Enums.ShadeType.ABOVE, new Color(255, 100, 100, 50), false, true));
        rsiDisplay.addRow(new ShadeDescriptor(Inputs.BOTTOM_FILL, "Oversold Zone", Inputs.BOTTOM_GUIDE, RSI_LINE, 
            Enums.ShadeType.BELOW, new Color(100, 255, 100, 50), false, true));
        
        // RSI Guides
        var rsiGuides = tab.addGroup("RSI Guides");
        rsiGuides.addRow(new GuideDescriptor(Inputs.TOP_GUIDE, "Overbought", 70, 1, 100, 1, true));
        var midGuide = new GuideDescriptor(Inputs.MIDDLE_GUIDE, "Middle", 50, 1, 100, 1, true);
        midGuide.setDash(new float[] {3, 3});
        rsiGuides.addRow(midGuide);
        rsiGuides.addRow(new GuideDescriptor(Inputs.BOTTOM_GUIDE, "Oversold", 30, 1, 100, 1, true));
        
        // V-Pattern Lines
        var patternLines = tab.addGroup("V-Pattern Lines");
        patternLines.addRow(new PathDescriptor(VTOP_LINE, "V-Top Line", defaults.getRed(), 2.0f, null, true, false, true));
        patternLines.addRow(new PathDescriptor(VBOT_LINE, "V-Bottom Line", defaults.getGreen(), 2.0f, null, true, false, true));
        patternLines.addRow(new ColorDescriptor(VTOP_COLOR, "V-Top Color", defaults.getRed()));
        patternLines.addRow(new ColorDescriptor(VBOT_COLOR, "V-Bottom Color", defaults.getGreen()));
        
        // ===== MARKERS TAB =====
        tab = sd.addTab("Markers");
        
        // RSI V-Pattern Markers
        var rsiMarkers = tab.addGroup("V-Pattern Markers");
        rsiMarkers.addRow(new MarkerDescriptor(VTOP_MARKER, "V-Top (Bearish)", 
            Enums.MarkerType.TRIANGLE, Enums.Size.MEDIUM, defaults.getRed(), defaults.getLineColor(), true, true));
        rsiMarkers.addRow(new MarkerDescriptor(VBOT_MARKER, "V-Bottom (Bullish)", 
            Enums.MarkerType.TRIANGLE, Enums.Size.MEDIUM, defaults.getGreen(), defaults.getLineColor(), true, true));
        
        // Quick Settings
        sd.addQuickSettings(Inputs.INPUT, RSI_METHOD);
        sd.addQuickSettings(new SliderDescriptor(RSI_PERIOD, "RSI Period", 10, 2, 50, true, () -> Enums.Icon.SINE_WAVE.get()));
        sd.addQuickSettings(new SliderDescriptor(SWING_STRENGTH, "Swing", 5, 1, 20, true, () -> Enums.Icon.SINE_WAVE.get()));
        
        // ===== RUNTIME DESCRIPTOR =====
        var desc = createRD();
        
        // Export values
        desc.exportValue(new ValueDescriptor(Values.RSI, "RSI", new String[] {RSI_PERIOD}));
        
        // Declare signals
        desc.declareSignal(Signals.V_TOP_BEARISH, "RSI V-Top (Bearish)");
        desc.declareSignal(Signals.V_BOTTOM_BULLISH, "RSI V-Bottom (Bullish)");
        
        // ===== RSI PLOT =====
        desc.setLabelSettings(Inputs.INPUT, RSI_PERIOD, SWING_STRENGTH);
        desc.setLabelPrefix("RSI V");
        desc.declarePath(Values.RSI, RSI_LINE);
        desc.declareIndicator(Values.RSI, RSI_IND);
        desc.setMaxBottomValue(15);
        desc.setMinTopValue(85);
        desc.setRangeKeys(Values.RSI);
        desc.setMinTick(0.1);
        
        debug("EWI RSI V-Patterns study initialized");
    }

    @Override
    public void onLoad(Defaults defaults)
    {
        int rsiPeriod = getSettings().getInteger(RSI_PERIOD, 10);
        int swingStrength = getSettings().getInteger(SWING_STRENGTH, 5);
        
        int minBars = rsiPeriod + swingStrength * 6;
        setMinBars(minBars);
        
        debug("EWI RSI V-Patterns loaded. Settings: RSI(" + rsiPeriod + ") Swing(" + swingStrength + 
              ") MinBars=" + minBars);
    }

    @Override
    protected void calculate(int index, DataContext ctx)
    {
        var series = ctx.getDataSeries();
        var settings = getSettings();
        
        // Get settings
        int rsiPeriod = settings.getInteger(RSI_PERIOD, 10);
        var rsiMethod = settings.getMAMethod(RSI_METHOD, Enums.MAMethod.SMMA);
        var rsiInput = settings.getInput(Inputs.INPUT, Enums.BarInput.CLOSE);
        
        // ===== RSI CALCULATION =====
        // Calculate RSI components first (needed for moving average)
        if (index >= 1) {
            double v1 = series.getDouble(index, rsiInput, 0);
            double v2 = series.getDouble(index - 1, rsiInput, 0);
            double diff = v1 - v2;
            double up = diff > 0 ? diff : 0;
            double down = diff < 0 ? Math.abs(diff) : 0;
            series.setDouble(index, Values.RSI_UP, up);
            series.setDouble(index, Values.RSI_DOWN, down);
        }
        
        // Calculate RSI value
        if (index > rsiPeriod) {
            Double avgUp = series.ma(rsiMethod, index, rsiPeriod, Values.RSI_UP);
            Double avgDown = series.ma(rsiMethod, index, rsiPeriod, Values.RSI_DOWN);
            if (avgUp != null && avgDown != null) {
                double rsi;
                if (avgDown == 0) {
                    rsi = avgUp == 0 ? 50.0 : 100.0;  // No movement = 50, all up = 100
                } else {
                    double rs = avgUp / avgDown;
                    rsi = 100.0 - (100.0 / (1.0 + rs));
                }
                series.setDouble(index, Values.RSI, rsi);
            }
            series.setComplete(index);
        } else {
            series.setComplete(index, false);
        }
    }

    @Override
    protected void calculateValues(DataContext ctx)
    {
        // First, run the standard calculation for all bars
        super.calculateValues(ctx);
        
        // Then detect V-patterns on the complete data
        info("calculateValues called - detecting V patterns on historical data");
        detectVPatterns(ctx);
    }

    @Override
    public void onBarClose(DataContext ctx)
    {
        // Detect V-Top and V-Bottom patterns on real-time bar close
        detectVPatterns(ctx);
    }
    
    /**
     * Detect RSI V-Top and V-Bottom patterns using swing point analysis.
     * Scans ALL consecutive swing point triplets, not just the last 3.
     */
    private void detectVPatterns(DataContext ctx)
    {
        var series = ctx.getDataSeries();
        var settings = getSettings();
        int swingStrength = settings.getInteger(SWING_STRENGTH, 5);
        
        // Calculate swing points
        List<SwingPoint> swingPoints = series.calcSwingPoints(swingStrength);
        if (swingPoints == null) {
            debug("No swing points found (null)");
            return;
        }
        if (swingPoints.size() < 3) {
            debug("Not enough swing points: " + swingPoints.size());
            return;
        }
        
        // Separate swing highs and lows
        List<SwingPoint> swingHighs = new ArrayList<>();
        List<SwingPoint> swingLows = new ArrayList<>();
        
        for (SwingPoint sp : swingPoints) {
            if (sp.isTop()) {
                swingHighs.add(sp);
            } else {
                swingLows.add(sp);
            }
        }
        
        debug("Found " + swingPoints.size() + " swing points: " + swingHighs.size() + " highs, " + swingLows.size() + " lows");
        
        // Detect V-Top patterns - scan ALL consecutive triplets
        if (swingHighs.size() >= 3) {
            detectAllVTops(ctx, series, swingHighs);
        }
        
        // Detect V-Bottom patterns - scan ALL consecutive triplets
        if (swingLows.size() >= 3) {
            detectAllVBottoms(ctx, series, swingLows);
        }
    }
    
    /**
     * Scan all consecutive triplets of swing highs for V-Top patterns
     */
    private void detectAllVTops(DataContext ctx, DataSeries series, List<SwingPoint> swingHighs)
    {
        var settings = getSettings();
        PathInfo vTopPath = settings.getPath(VTOP_LINE);
        Color vTopColor = settings.getColor(VTOP_COLOR, Color.RED);
        
        // Scan all consecutive triplets
        for (int i = 0; i <= swingHighs.size() - 3; i++) {
            SwingPoint h1 = swingHighs.get(i);
            SwingPoint h2 = swingHighs.get(i + 1);
            SwingPoint h3 = swingHighs.get(i + 2);
            
            int idxH1 = h1.getIndex();
            int idxH2 = h2.getIndex();
            int idxH3 = h3.getIndex();
            
            if (idxH1 < 0 || idxH2 < 0 || idxH3 < 0 || 
                idxH1 >= series.size() || idxH2 >= series.size() || idxH3 >= series.size()) {
                continue;
            }
            
            // Check if already detected at this bar
            Boolean alreadyDetected = series.getBoolean(idxH3, Values.V_TOP);
            if (alreadyDetected != null && alreadyDetected) continue;
            
            // Get price values (High for swing highs)
            double priceH1 = series.getHigh(idxH1);
            double priceH2 = series.getHigh(idxH2);
            double priceH3 = series.getHigh(idxH3);
            
            // Get RSI values
            Double rsiH1 = series.getDouble(idxH1, Values.RSI);
            Double rsiH2 = series.getDouble(idxH2, Values.RSI);
            Double rsiH3 = series.getDouble(idxH3, Values.RSI);
            
            if (rsiH1 == null || rsiH2 == null || rsiH3 == null) continue;
            
            // V-Top conditions:
            // 1. Price H2 > Price H1 (higher high)
            // 2. RSI H2 < RSI H1 (divergence - lower RSI high)
            // 3. Price H3 > Price H2 (even higher high)
            // 4. RSI H3 > RSI H2 (RSI turns up, completing V shape)
            
            boolean condition1 = priceH2 > priceH1;
            boolean condition2 = rsiH2 < rsiH1;  // Divergence
            boolean condition3 = priceH3 > priceH2;
            boolean condition4 = rsiH3 > rsiH2;  // V shape in RSI
            
            if (condition1 && condition2 && condition3 && condition4) {
                series.setBoolean(idxH3, Values.V_TOP, true);
                
                info("V-TOP DETECTED at indices " + idxH1 + "->" + idxH2 + "->" + idxH3 + 
                     " Prices: " + Util.round(priceH1, 2) + "/" + Util.round(priceH2, 2) + "/" + Util.round(priceH3, 2) +
                     " RSI: " + Util.round(rsiH1, 1) + "/" + Util.round(rsiH2, 1) + "/" + Util.round(rsiH3, 1));
                
                // Draw connecting lines on RSI plot
                if (vTopPath.isEnabled()) {
                    drawVPatternLines(series, idxH1, idxH2, idxH3, rsiH1, rsiH2, rsiH3, vTopColor, true);
                }
                
                // Draw marker at point 3
                MarkerInfo marker = settings.getMarker(VTOP_MARKER);
                if (marker.isEnabled()) {
                    Coordinate c = new Coordinate(series.getStartTime(idxH3), rsiH3);
                    String msg = "V-Top (Bearish)\nP1=" + Util.round(priceH1, 2) + " P2=" + Util.round(priceH2, 2) + " P3=" + Util.round(priceH3, 2) +
                                "\nR1=" + Util.round(rsiH1, 1) + " R2=" + Util.round(rsiH2, 1) + " R3=" + Util.round(rsiH3, 1);
                    Marker m = new Marker(c, Position.TOP, marker, msg);
                    m.setTextValue("V-Top");
                    addFigure(m);
                }
                
                ctx.signal(idxH3, Signals.V_TOP_BEARISH, 
                    "RSI V-Top Pattern - Potential reversal at " + Util.round(priceH3, 2), 
                    round(priceH3));
            }
        }
    }
    
    /**
     * Scan all consecutive triplets of swing lows for V-Bottom patterns
     */
    private void detectAllVBottoms(DataContext ctx, DataSeries series, List<SwingPoint> swingLows)
    {
        var settings = getSettings();
        PathInfo vBotPath = settings.getPath(VBOT_LINE);
        Color vBotColor = settings.getColor(VBOT_COLOR, Color.GREEN);
        
        // Scan all consecutive triplets
        for (int i = 0; i <= swingLows.size() - 3; i++) {
            SwingPoint l1 = swingLows.get(i);
            SwingPoint l2 = swingLows.get(i + 1);
            SwingPoint l3 = swingLows.get(i + 2);
            
            int idxL1 = l1.getIndex();
            int idxL2 = l2.getIndex();
            int idxL3 = l3.getIndex();
            
            if (idxL1 < 0 || idxL2 < 0 || idxL3 < 0 || 
                idxL1 >= series.size() || idxL2 >= series.size() || idxL3 >= series.size()) {
                continue;
            }
            
            // Check if already detected at this bar
            Boolean alreadyDetected = series.getBoolean(idxL3, Values.V_BOTTOM);
            if (alreadyDetected != null && alreadyDetected) continue;
            
            // Get price values (Low for swing lows)
            double priceL1 = series.getLow(idxL1);
            double priceL2 = series.getLow(idxL2);
            double priceL3 = series.getLow(idxL3);
            
            // Get RSI values
            Double rsiL1 = series.getDouble(idxL1, Values.RSI);
            Double rsiL2 = series.getDouble(idxL2, Values.RSI);
            Double rsiL3 = series.getDouble(idxL3, Values.RSI);
            
            if (rsiL1 == null || rsiL2 == null || rsiL3 == null) continue;
            
            // V-Bottom conditions:
            // 1. Price L2 < Price L1 (lower low)
            // 2. RSI L2 > RSI L1 (divergence - higher RSI low)
            // 3. Price L3 < Price L2 (even lower low)
            // 4. RSI L3 < RSI L2 (RSI turns down, completing inverted V shape)
            
            boolean condition1 = priceL2 < priceL1;
            boolean condition2 = rsiL2 > rsiL1;  // Divergence
            boolean condition3 = priceL3 < priceL2;
            boolean condition4 = rsiL3 < rsiL2;  // V shape in RSI
            
            if (condition1 && condition2 && condition3 && condition4) {
                series.setBoolean(idxL3, Values.V_BOTTOM, true);
                
                info("V-BOTTOM DETECTED at indices " + idxL1 + "->" + idxL2 + "->" + idxL3 + 
                     " Prices: " + Util.round(priceL1, 2) + "/" + Util.round(priceL2, 2) + "/" + Util.round(priceL3, 2) +
                     " RSI: " + Util.round(rsiL1, 1) + "/" + Util.round(rsiL2, 1) + "/" + Util.round(rsiL3, 1));
                
                // Draw connecting lines on RSI plot
                if (vBotPath.isEnabled()) {
                    drawVPatternLines(series, idxL1, idxL2, idxL3, rsiL1, rsiL2, rsiL3, vBotColor, false);
                }
                
                // Draw marker at point 3
                MarkerInfo marker = settings.getMarker(VBOT_MARKER);
                if (marker.isEnabled()) {
                    Coordinate c = new Coordinate(series.getStartTime(idxL3), rsiL3);
                    String msg = "V-Bottom (Bullish)\nP1=" + Util.round(priceL1, 2) + " P2=" + Util.round(priceL2, 2) + " P3=" + Util.round(priceL3, 2) +
                                "\nR1=" + Util.round(rsiL1, 1) + " R2=" + Util.round(rsiL2, 1) + " R3=" + Util.round(rsiL3, 1);
                    Marker m = new Marker(c, Position.BOTTOM, marker, msg);
                    m.setTextValue("V-Bot");
                    addFigure(m);
                }
                
                ctx.signal(idxL3, Signals.V_BOTTOM_BULLISH, 
                    "RSI V-Bottom Pattern - Potential reversal at " + Util.round(priceL3, 2), 
                    round(priceL3));
            }
        }
    }
    
    /**
     * Draw the V-pattern lines connecting points 1, 2, 3 on the RSI plot
     * Also draws number labels at each point
     * 
     * NOTE: Lines connect RSI values at PRICE swing point bars (per EWI methodology)
     */
    private void drawVPatternLines(DataSeries series, int idx1, int idx2, int idx3, 
                                   double rsi1, double rsi2, double rsi3, Color color, boolean isTop)
    {
        // Get times for each point
        long time1 = series.getStartTime(idx1);
        long time2 = series.getStartTime(idx2);
        long time3 = series.getStartTime(idx3);
        
        // Verify RSI values from series match what we're drawing
        Double verifyRsi1 = series.getDouble(idx1, Values.RSI);
        Double verifyRsi2 = series.getDouble(idx2, Values.RSI);
        Double verifyRsi3 = series.getDouble(idx3, Values.RSI);
        
        debug("Drawing V-pattern lines: idx1=" + idx1 + " idx2=" + idx2 + " idx3=" + idx3);
        debug("  RSI values passed: R1=" + Util.round(rsi1, 2) + " R2=" + Util.round(rsi2, 2) + " R3=" + Util.round(rsi3, 2));
        debug("  RSI values from series: R1=" + (verifyRsi1 != null ? Util.round(verifyRsi1, 2) : "null") + 
              " R2=" + (verifyRsi2 != null ? Util.round(verifyRsi2, 2) : "null") + 
              " R3=" + (verifyRsi3 != null ? Util.round(verifyRsi3, 2) : "null"));
        
        // Use the verified RSI values from series
        double r1 = verifyRsi1 != null ? verifyRsi1 : rsi1;
        double r2 = verifyRsi2 != null ? verifyRsi2 : rsi2;
        double r3 = verifyRsi3 != null ? verifyRsi3 : rsi3;
        
        // Create coordinates for each point
        Coordinate c1 = new Coordinate(time1, r1);
        Coordinate c2 = new Coordinate(time2, r2);
        Coordinate c3 = new Coordinate(time3, r3);
        
        // Draw line from point 1 to point 2
        Line line1 = new Line(c1, c2);
        line1.setColor(color);
        line1.setStroke(new java.awt.BasicStroke(2.0f));
        addFigure((Figure)line1);
        
        // Draw line from point 2 to point 3
        Line line2 = new Line(c2, c3);
        line2.setColor(color);
        line2.setStroke(new java.awt.BasicStroke(2.0f));
        addFigure((Figure)line2);
        
        // Draw number labels at each point
        Font labelFont = new Font("SansSerif", Font.BOLD, 12);
        Color bgColor = new Color(255, 255, 255, 200); // Semi-transparent white background
        Enums.StackPolicy stackPolicy = isTop ? Enums.StackPolicy.ABOVE : Enums.StackPolicy.BELOW;
        
        // Label "1" at point 1
        Label label1 = new Label("1", labelFont, bgColor, color);
        label1.setLocation(time1, r1);
        label1.setStackPolicy(stackPolicy);
        addFigure((Figure)label1);
        
        // Label "2" at point 2
        Label label2 = new Label("2", labelFont, bgColor, color);
        label2.setLocation(time2, r2);
        label2.setStackPolicy(stackPolicy);
        addFigure((Figure)label2);
        
        // Label "3" at point 3
        Label label3 = new Label("3", labelFont, bgColor, color);
        label3.setLocation(time3, r3);
        label3.setStackPolicy(stackPolicy);
        addFigure((Figure)label3);
        
        debug("Drew V-pattern at times: t1=" + time1 + " t2=" + time2 + " t3=" + time3);
        debug("Drew V-pattern at RSI: r1=" + Util.round(r1, 2) + " r2=" + Util.round(r2, 2) + " r3=" + Util.round(r3, 2));
    }
}
