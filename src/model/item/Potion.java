package model.item;

public final class Potion implements Item {

    public static final int HEAL = 50;                  
    private final String icon = "/textures/potion.png";

    private boolean consumed = false;

    @Override public String name()     { return "POTION"; }
    @Override public String iconPath() { return icon; }

    
    public boolean use(model.Player p){
        if (consumed) return false;
        p.heal(HEAL);
        consumed = true;
        return true;
    }

    public boolean isConsumed(){ return consumed; }
}
