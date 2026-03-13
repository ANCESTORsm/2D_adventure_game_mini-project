package model.item;

import java.io.Serializable;


public interface Item extends Serializable {
    String name();
    String iconPath();          
}
