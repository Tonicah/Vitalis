package es.tonicah.vitalis;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventoryArtTest {
    @Test void eachModelHasItsOwnTransparentSprite() throws IOException {
        var assets = Path.of("src/main/resources/assets/vitalis");
        var expected = new HashSet<>(Set.of("chart", "catalog", "microscope"));
        for (var c : Condition.values()) expected.add("case_" + c.id);
        try (var files = Files.list(assets.resolve("models/item"))) {
            files.filter(f -> f.toString().endsWith(".json"))
                 .forEach(f -> expected.add(f.getFileName().toString().replace(".json", "")));
        }
        for (String id : expected) {
            var json = Files.readString(assets.resolve("models/item/" + id + ".json"));
            var layers = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures");
            assertEquals("vitalis:item/" + id, layers.get("layer0").getAsString());
            var image = ImageIO.read(assets.resolve("textures/item/" + id + ".png").toFile());
            assertEquals(32, image.getWidth(), id);
            assertEquals(32, image.getHeight(), id);
            assertEquals(0, image.getRGB(0,0) >>> 24, id);
            int visible = 0;
            for (int pixel : image.getRGB(0,0,32,32,null,0,32)) {
                if ((pixel >>> 24) == 255) visible++;
            }
            assertTrue(visible > 100 && visible < 960, id);
        }
    }
}
