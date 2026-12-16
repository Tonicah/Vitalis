package es.tonicah.vitalis;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SymptomTest {
    @Test void allCasesHaveCues() {
        var used=EnumSet.noneOf(Symptom.class);
        for (Condition c:Condition.values()) {
            var profile=Symptom.profile(c);
            if (c == Condition.CONJUNCTIVITIS) assertEquals(List.of(Symptom.SNIFF), profile);
            else assertTrue(profile.size()>=2);
            assertEquals(profile.size(),new HashSet<>(profile).size());
            used.addAll(profile);
            assertTrue(Symptom.active(c,0,50).isEmpty());
        }
        assertEquals(EnumSet.allOf(Symptom.class),used);
        assertTrue(Symptom.active(Condition.COVID,900,10).isEmpty());
        assertEquals(Symptom.profile(Condition.PNEUMONIA),Symptom.active(Condition.FLU,1200,95));
        assertEquals(Symptom.profile(Condition.FLU),Symptom.active(Condition.FLU,1220,95));
        assertTrue(Symptom.RING.privateSound());
        assertFalse(Symptom.SNEEZE.privateSound());
    }

    @Test void intervalsIncludeEverySecondFromThirtyThroughOneHundredTwenty() {
        for (int i=0; i<=90; i++) assertEquals(30+i, Symptom.pauseSeconds(i));
        assertThrows(IllegalArgumentException.class, () -> Symptom.pauseSeconds(-1));
        assertThrows(IllegalArgumentException.class, () -> Symptom.pauseSeconds(91));
    }

    @Test void resourcesAndSubtitles() throws Exception {
        Path assets=Path.of("src/main/resources/assets/vitalis");
        var events=JsonParser.parseString(Files.readString(assets.resolve("sounds.json"))).getAsJsonObject();
        for (Symptom s:Symptom.values()) {
            var entry=events.getAsJsonObject(s.name().toLowerCase(Locale.ROOT));
            assertNotNull(entry);
            for (String lang:List.of("es_es","en_us")) {
                var translations=JsonParser.parseString(Files.readString(assets.resolve("lang/"+lang+".json"))).getAsJsonObject();
                assertTrue(translations.has(entry.get("subtitle").getAsString()));
            }
            assertTrue(entry.getAsJsonArray("sounds").size()>0);
            for (var clip:entry.getAsJsonArray("sounds")) {
                String name=clip.getAsJsonObject().get("name").getAsString();
                assertTrue(name.startsWith("vitalis:"));
                byte[] audio=Files.readAllBytes(assets.resolve("sounds/"+name.substring(8)+".ogg"));
                assertEquals("OggS",new String(audio,0,4,java.nio.charset.StandardCharsets.US_ASCII));
            }
        }
    }

    @Test void retchingUsesBothSelectedRecordings() throws Exception {
        var cues = Symptom.profile(Condition.GASTROENTERITIS);
        assertEquals(List.of(Symptom.STOMACH, Symptom.GASP, Symptom.RETCH), cues);
        assertFalse(Symptom.RETCH.privateSound());
        var json = Files.readString(Path.of("src/main/resources/assets/vitalis/sounds.json"));
        var clips = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("retch").getAsJsonArray("sounds");
        assertEquals(2, clips.size());
        for (int i=0; i<2; i++) {
            var clip = clips.get(i).getAsJsonObject();
            assertEquals("vitalis:retch"+(i+1), clip.get("name").getAsString());
            assertEquals(1, clip.get("weight").getAsInt());
        }
    }
}
