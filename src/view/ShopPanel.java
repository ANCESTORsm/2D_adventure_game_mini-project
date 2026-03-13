package view;

import model.Player;
import model.item.Item;
import model.item.Weapon;
import model.item.Potion;
import model.item.Armor;
import model.item.CastleKey;

import javax.swing.*;
import java.util.LinkedHashMap;
import java.util.Map;


public final class ShopPanel {

    
    private record Entry(String label, int cost, Item item) {}

    private static final Map<String,Entry> STOCK = new LinkedHashMap<>();
    static {
        
        STOCK.put("Axe   - 50g",
                new Entry("Axe   - 50g", 50,  new Weapon(Weapon.Type.AXE)));
        STOCK.put("Potion- 30g",
                new Entry("Potion- 30g", 30,  new Potion()));
        STOCK.put("Sword -100g",
                new Entry("Sword -100g",100, new Weapon(Weapon.Type.SILVER_SWORD)));
        STOCK.put("Armor - 80g",
                new Entry("Armor - 80g", 80,  new Armor(Armor.Kind.HEAVY)));
        STOCK.put("Castle Key-200g",
                new Entry("Castle Key-200g",200, new CastleKey()));
    }

    
    public static void open(JFrame parent, Player p) {
        while (true) {
            DefaultListModel<String> model = new DefaultListModel<>();
            for (Entry e : STOCK.values()) {
                model.addElement(e.label());
            }

            JList<String> list = new JList<>(model);
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setSelectedIndex(0);

            int choice = JOptionPane.showOptionDialog(parent,
                    new JScrollPane(list),
                    "SHOP – Gold: " + p.gold(),
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    new String[]{"Buy", "Done"},
                    "Buy");

            
            if (choice != JOptionPane.OK_OPTION) break;

            Entry selected = STOCK.values().stream()
                    .skip(list.getSelectedIndex())
                    .findFirst().orElse(null);

            
            if (selected == null || p.gold() < selected.cost()) {
                JOptionPane.showMessageDialog(parent,
                        "Not enough gold!",
                        "SHOP",
                        JOptionPane.WARNING_MESSAGE);
                continue;
            }

            
            p.addGold(-selected.cost());
            p.addItem(selected.item());
        }

        
        parent.requestFocusInWindow();
    }
}
