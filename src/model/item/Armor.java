package model.item;


public final class Armor implements Item {

    public enum Kind {
        HEAVY("/textures/armor.png", 0.50f);    

        public final String icon;
        public final float reduction;           

        Kind(String icon, float reduction) {
            this.icon      = icon;
            this.reduction = reduction;
        }
    }

    private final Kind kind;

    public Armor(Kind kind) {
        this.kind = kind;
    }

    @Override
    public String name() {
        return kind.name() + " Armor";
    }

    @Override
    public String iconPath() {
        return kind.icon;
    }

    
    public float reduction() {
        return kind.reduction;
    }

    public Kind kind() {
        return kind;
    }
}
