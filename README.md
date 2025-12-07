# EWI RSI V-Patterns Study for MotiveWave

A MotiveWave custom study that identifies RSI V-Top and V-Bottom reversal patterns based on Elliott Wave International's trading methodology from the Trader's Classroom Collection.

## Overview

This study implements technical pattern recognition for the Relative Strength Index (RSI) oscillator, specifically:

- **V-Top (Bearish)**: Three consecutive price highs where RSI shows divergence at point 2, then forms a "V" shape
- **V-Bottom (Bullish)**: Three consecutive price lows where RSI shows divergence at point 2, then forms an inverted "V" shape

Based on the methodology described in "A Potential New Category Of Patterns To Look For" from Elliott Wave International's Trader's Classroom Collection (Volume 6).

## Features

### Pattern Detection

- **V-Top Pattern**: Detects bearish reversal patterns with the following conditions:
  - Price makes 3 higher highs (1 → 2 → 3)
  - RSI at point 2 is LOWER than point 1 (divergence)
  - RSI at point 3 is HIGHER than point 2 (V-shape formation)

- **V-Bottom Pattern**: Detects bullish reversal patterns with the following conditions:
  - Price makes 3 lower lows (1 → 2 → 3)
  - RSI at point 2 is HIGHER than point 1 (divergence)
  - RSI at point 3 is LOWER than point 2 (inverted V-shape)

### Visual Indicators

- **Connecting Lines**: Draws lines connecting points 1→2→3 on the RSI subplot
- **Numbered Labels**: Shows "1", "2", "3" labels at each swing point
- **Pattern Markers**: Triangle markers at pattern completion (point 3)
- **Color-Coded**: Red for V-Tops (bearish), Green for V-Bottoms (bullish)

### Configuration Options

- **RSI Settings**:
  - Input: Close (default), High, Low, Open, etc.
  - Method: SMMA (default), SMA, EMA, WMA, etc.
  - Period: 10 (default), adjustable 2-999

- **Pattern Detection**:
  - Swing Strength: 5 (default), adjustable 1-50
  - Controls how many bars define a swing point

- **Visual Customization**:
  - RSI Line color and style
  - Overbought/Oversold guide lines (70/30)
  - V-Top line color (default: Red)
  - V-Bottom line color (default: Green)
  - Marker styles and sizes

## Installation

### Using Ant (Development)

1. Navigate to the project directory:
   ```bash
   cd "MW_EWIRSIPatterns_Study"
   ```

2. Compile and deploy to MotiveWave:
   ```bash
   ant clean deploy
   ```

3. Restart MotiveWave or wait for auto-reload

### Using JAR (Distribution)

1. Build the JAR file:
   ```bash
   ant jar
   ```

2. Deploy the JAR:
   ```bash
   ant deploy_jar
   ```

3. Restart MotiveWave

## Usage

1. **Add to Chart**: Right-click chart → Add Study → QSE Works → EWI RSI V-Patterns

2. **Configure Settings**:
   - Adjust RSI period (default: 10)
   - Set swing strength (lower = more patterns, higher = fewer but stronger)
   - Customize colors and visual styles

3. **Interpret Patterns**:
   - **V-Top**: Look for potential bearish reversals when detected
   - **V-Bottom**: Look for potential bullish reversals when detected
   - Patterns generate trading signals visible in the Alerts panel

## How It Works

Per the EWI methodology:

1. **Calculate RSI**: Standard RSI calculation on price data

2. **Find Swing Points**: Identifies swing highs/lows in PRICE using configurable strength

3. **Check Divergence**: At each triplet of swings, checks if:
   - Point 2 shows divergence (RSI moves opposite to price)
   - Point 3 completes the V-shape (RSI reverses direction)

4. **Draw Pattern**: When conditions are met:
   - Connects points 1→2→3 with lines on RSI subplot
   - Adds numbered labels at each point
   - Places marker at point 3

**Important**: Lines connect RSI values at the bars where PRICE made swing points, not where RSI peaks/troughs occur. This is intentional per EWI methodology to identify divergence.

## Requirements

- MotiveWave 6.0 or later
- Java 11 or later

## Build System

- **Ant**: Apache Ant build system
- **Libraries**: MotiveWave SDK (mwave_sdk.jar)

## Project Structure

```
MW_EWIRSIPatterns_Study/
├── build.xml                          # Ant build script
├── README.md                          # This file
├── src/
│   └── com/
│       └── qseworks/
│           └── ewi/
│               └── EWIRSIPatterns.java  # Main study implementation
└── build/                            # Generated (not in repo)
    ├── classes/                      # Compiled .class files
    └── jar/                          # JAR distribution
```

## References

- **Elliott Wave International**: Trader's Classroom Collection, Volume 6
- **Article**: "A Potential New Category Of Patterns To Look For" (January 2011)
- **MotiveWave SDK**: https://www.motivewave.com/sdk/

## License

See LICENSE file for details.

## Author

QSE Works
- Email: support@qseworks.com
- Website: https://qseworks.com

## Version History

### 1.0 (Initial Release)
- V-Top pattern detection
- V-Bottom pattern detection  
- Visual line drawing on RSI subplot
- Numbered labels at swing points
- Customizable settings
- Trading signal generation

