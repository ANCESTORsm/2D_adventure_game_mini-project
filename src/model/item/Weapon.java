package model.item;

import java.io.Serializable;


public final class Weapon implements Item, Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        AXE("/textures/axe.png",           4, 1200),
        SILVER_SWORD("/textures/sword.png", 6,  600),
        BOW("/textures/bow.png",           4,  900);

        private final String iconPath;
        private final int    damage;
        private final int    cooldownMs;

        Type(String iconPath, int damage, int cooldownMs) {
            this.iconPath   = iconPath;
            this.damage     = damage;
            this.cooldownMs = cooldownMs;
        }

        public String iconPath()   { return iconPath; }
        public int    damage()     { return damage;   }
        public int    cooldownMs() { return cooldownMs; }
    }

    private final Type type;

    public Weapon(Type type) {
        this.type = type;
    }

    @Override public String name()       { return type.name();      }
    @Override public String iconPath()   { return type.iconPath();  }
    public int    damage()               { return type.damage();    }
    public int    cooldownMs()           { return type.cooldownMs(); }
}
