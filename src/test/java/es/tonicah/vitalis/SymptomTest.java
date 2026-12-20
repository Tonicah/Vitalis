package es.tonicah.vitalis;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SymptomTest {
    @Test void appendicitisIncludesRetching() {
        assertEquals(List.of(Symptom.GASP, Symptom.SIGH, Symptom.PULSE, Symptom.RETCH),
                Symptom.profile(Condition.APPENDICITIS));
    }

    @Test void allCasesHaveCues() {
        var used=EnumSet.noneOf(Symptom.class);
        for (Condition c:Condition.values()) {
            var profile=Symptom.profile(c);
            assertTrue(profile.size()>=2);
            assertEquals(profile.size(),new HashSet<>(profile).size());
            used.addAll(profile);
            assertTrue(Symptom.active(c,0,50).isEmpty());
        }
        assertEquals(EnumSet.allOf(Symptom.class),used);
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
    private NaturalCases.Symptoms symptoms(Condition condition, CompoundTag state, CompoundTag partner) {
        return new NaturalCases.Symptoms(condition, state, 1000, 2, 600, partner);
    }

    private CaseSounds.Emission at(CompoundTag data, int second, NaturalCases.Symptoms... cases) {
        data.putLong("age", second);
        return CaseSounds.schedule(data, List.of(cases), cases[0], true, bound -> 0);
    }

    @Test void overlappingProfilesShareOneCadenceAcrossTransitions() {
        var data = new CompoundTag();
        var primary = new CompoundTag();
        var secondary = new CompoundTag();
        var cold = symptoms(Condition.COLD, primary, secondary);
        var sinusitis = symptoms(Condition.SINUSITIS, secondary, primary);
        assertNull(at(data, 0, cold));
        var cues = EnumSet.noneOf(Symptom.class);
        for (int i = 1; i < 93; i++) {
            var emission = at(data, i, cold, sinusitis);
            if (i % 30 == 3) assertTrue(cues.add(emission.cue()));
            else assertNull(emission);
        }
        assertEquals(EnumSet.copyOf(Symptom.profile(Condition.COLD)), cues);
        assertNotNull(at(data, 93, symptoms(Condition.COLD, primary, null)));
    }

    @Test void identicalProfilesAndSurvivorRespectTheSameClock() {
        var data = new CompoundTag();
        var a = symptoms(Condition.SINUSITIS, new CompoundTag(), null);
        var b = symptoms(Condition.SINUSITIS, new CompoundTag(), null);
        assertNull(at(data, 0, a, b));
        assertEquals(Symptom.SNEEZE, at(data, 3, a, b).cue());
        assertNull(at(data, 6, a, b));
        var clock = data.getCompound("cueClock");
        assertEquals(33L, clock.getLong(Symptom.SNEEZE.name()));
        clock.putLong(Symptom.SNIFF.name(), 34L);
        assertNull(at(data, 32, b));
        assertEquals(Symptom.SNEEZE, at(data, 33, b).cue());
    }

    @Test void disjointComplicationAlternatesAndOtherCasesKeepTheirTurn() {
        var data = new CompoundTag();
        var primary = new CompoundTag();
        var secondary = new CompoundTag();
        var cold = symptoms(Condition.COLD, primary, secondary);
        var ear = symptoms(Condition.OTITIS, secondary, primary);
        var food = symptoms(Condition.GASTROENTERITIS, new CompoundTag(), null);
        assertNull(at(data, 0, cold, ear, food));
        var cues = EnumSet.noneOf(Symptom.class);
        for (int i = 0; i < 3; i++) {
            int time = 3 + 30 * i;
            assertSame(cold, at(data, time, cold, ear, food).source());
            assertNull(at(data, time + 2, cold, ear, food));
            var sound = at(data, time + 3, cold, ear, food);
            assertSame(ear, sound.source());
            cues.add(sound.cue());
            assertSame(food, at(data, time + 6, cold, ear, food).source());
        }
        assertEquals(EnumSet.of(Symptom.RING, Symptom.MUFFLE), cues);
    }
    @Test void partialOverlapKeepsBothExclusiveSetsAndOneSharedClock() {
        var data = new CompoundTag();
        var primary = new CompoundTag();
        var secondary = new CompoundTag();
        var bronchitis = symptoms(Condition.BRONCHITIS, primary, secondary);
        var pneumonia = symptoms(Condition.PNEUMONIA, secondary, primary);
        assertNull(at(data, 0, bronchitis, pneumonia));
        var cues = EnumSet.noneOf(Symptom.class);
        int shared = 0;
        for (int i = 3; i <= 66; i++) {
            var emission = at(data, i, bronchitis, pneumonia);
            if (emission == null) continue;
            cues.add(emission.cue());
            if (emission.cue() == Symptom.DEEP_COUGH) shared++;
        }
        assertEquals(1, shared);
        assertEquals(EnumSet.of(Symptom.COUGH, Symptom.DEEP_COUGH, Symptom.WHEEZE,
                Symptom.BREATH, Symptom.GASP), cues);
    }
}
