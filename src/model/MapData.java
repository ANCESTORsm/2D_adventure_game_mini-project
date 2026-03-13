package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


final class MapData implements Serializable {

    static final int W = 20, H = 15;

    final TileType[][] tiles;
    final List<Enemy>     enemies    = new ArrayList<>();
    final List<Obstacle>  obstacles  = new ArrayList<>();

    MapData(TileType[][] tiles) { this.tiles = tiles; }

    TileType tile(int x, int y) { return tiles[x][y]; }
}
