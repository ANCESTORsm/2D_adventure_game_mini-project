package engine;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;


public final class ResourceLoader {
    private static final Map<String, BufferedImage> cache = new HashMap<>();
    public static BufferedImage get(String path){
        return cache.computeIfAbsent(path,p->{
            try { return ImageIO.read(ResourceLoader.class.getResource(p)); }
            catch (Exception e){ throw new RuntimeException("Missing asset: "+p,e); }
        });
    }
    private ResourceLoader(){}
}
