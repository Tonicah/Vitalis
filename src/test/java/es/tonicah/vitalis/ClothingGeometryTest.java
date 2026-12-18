package es.tonicah.vitalis;

import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClothingGeometryTest {
    @Test void bootsEncloseSkinAndBothTrouserStyles() {
        for (boolean left : List.of(true, false)) {
            for (var pants : List.of(Garment.THERMAL_PANTS, Garment.BIO_LEGGINGS)) {
                var parts = ClothingGeometry.leg(pants, left);
                var leg = parts.getFirst();
                assertTrue(leg.x() < -2.25 && leg.x() + leg.width() > 2.25);
                assertTrue(leg.z() < -2.25 && leg.z() + leg.depth() > 2.25);
                assertTrue(leg.y() < -.25 && leg.y() + leg.height() > 12.25);
                for (var boots : List.of(Garment.RAIN_BOOTS, Garment.WADERS, Garment.BIO_BOOTS)) {
                    var boxes = ClothingGeometry.leg(boots, left);
                    var shaft = boxes.getFirst();
                    assertEquals(boots == Garment.WADERS ? 2 : 6, shaft.y());
                    assertTrue(shaft.y() + shaft.height() >= boxes.getLast().y());
                    for (var box : parts) {
                        assertTrue(shaft.x() < box.x() && shaft.x() + shaft.width() > box.x() + box.width());
                        assertTrue(shaft.z() < box.z() && shaft.z() + shaft.depth() > box.z() + box.depth());
                    }
                    var sole = boxes.getLast();
                    assertTrue(sole.y() + sole.height() > leg.y() + leg.height());
                }
            }
        }
    }

    @Test void sleevesAndGlovesCoverOuterSkinOnBothArms() {
        for (boolean slim : List.of(true, false)) {
            for (boolean left : List.of(true, false)) {
                var parts = ClothingGeometry.sleeve(slim, left, 544, 896, false, true);
                int start = left ? -1 : slim ? -2 : -3;
                for (var box : parts) {
                    assertTrue(box.x() < start - .25 && box.x() + box.width() > start + (slim ? 3 : 4) + .25);
                    assertTrue(box.z() < -2.25 && box.z() + box.depth() > 2.25);
                }
                var arm = parts.getFirst();
                var glove = parts.getLast();
                assertTrue(arm.y() < (slim ? -2.75 : -2.25));
                assertTrue(arm.y() + arm.height() > glove.y());
                assertTrue(glove.y() + glove.height() > 10.25);
                assertTrue(parts.get(1).width() > glove.width() && glove.width() > arm.width());
            }
        }
    }

    @Test void legTexturesStayInsideOpaqueAtlasBands() throws Exception {
        var atlas = ImageIO.read(getClass().getResource("/assets/vitalis/textures/entity/wardrobe.png"));
        assertEquals(64, atlas.getWidth());
        assertEquals(1024, atlas.getHeight());
        for (var garment : List.of(Garment.THERMAL_PANTS, Garment.BIO_LEGGINGS, Garment.RAIN_BOOTS,
                Garment.WADERS, Garment.BIO_BOOTS)) {
            for (var box : ClothingGeometry.leg(garment, true)) {
                assertTrue(box.depth() + box.height() < 32);
                for (int x = 0; x < 2 * (box.width() + box.depth()); x++) {
                    for (int y = box.row(); y < box.row() + box.depth() + box.height(); y++) {
                        assertEquals(255, atlas.getRGB(x, y) >>> 24);
                    }
                }
            }
        }
    }
}
