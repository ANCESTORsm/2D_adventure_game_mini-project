package model.item;

import java.io.Serializable;


public final class CastleKey implements Item, Serializable {
    private static final long serialVersionUID = 1L;

    
    private static final String ICON_PATH = "/textures/castleKey.png";

    @Override
    public String name() {
        return "Castle Key";
    }

    @Override
    public String iconPath() {
        return ICON_PATH;
    }
}
