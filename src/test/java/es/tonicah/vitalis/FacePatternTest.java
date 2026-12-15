package es.tonicah.vitalis;

import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FacePatternTest {
    @Test void onlyFourConditionsUseTheThreePhaseFrames() {
        for (var c : Condition.values()) {
            int start = switch (c) {
                case CHICKENPOX -> 1;
                case ANEMIA -> 4;
                case GASTROENTERITIS -> 7;
                case SCULK -> 10;
                default -> 0;
            };
            assertEquals(start, FacePattern.frame(c, 2700));
            assertEquals(start, FacePattern.frame(c, 1801));
            assertEquals(start == 0 ? 0 : start + 1, FacePattern.frame(c, 1800));
            assertEquals(start == 0 ? 0 : start + 2, FacePattern.frame(c, 600));
            assertEquals(0, FacePattern.frame(c, 0));
        }
    }

    @Test void eachTileHasVisibleMarksAndLeavesTheEyeAreaClear() throws Exception {
        var image = ImageIO.read(Path.of("src/main/resources/assets/vitalis/textures/entity/faces.png").toFile());
        assertEquals(16 * FacePattern.COLUMNS, image.getWidth());
        assertEquals(16 * FacePattern.ROWS * FacePattern.VARIANTS, image.getHeight());
        for (int u = 0; u < image.getWidth(); u += 16) {
            for (int v = 0; v < image.getHeight(); v += 16) {
                int visible = 0;
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) {
                    int alpha = image.getRGB(u+x, v+y) >>> 24;
                    if (x >= 2 && x < 14 && y >= 8 && y < 12) assertEquals(0, alpha);
                    if (alpha > 0) visible++;
                }
                assertTrue(visible > 0);
            }
        }
    }
}
