package com.trading.simulator;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* Swing's default look remains usable. */ }
            DataStore dataStore = new DataStore("storage");
            Market market = dataStore.loadMarket("data/stocks.csv");
            TradingPlatform platform = dataStore.loadOrCreate(market);
            new TradingPlatformGUI(platform, dataStore).setVisible(true);
        });
    }
}
