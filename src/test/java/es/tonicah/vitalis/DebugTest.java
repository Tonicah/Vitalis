package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import static org.junit.jupiter.api.Assertions.*;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class DebugTest {
    @Test void readablePercentagesPreserveCloseDecisions() {
        assertEquals("10%", DebugText.percent(.1));
        assertEquals("50%", DebugText.percent(.5));
        assertEquals("0,0563%", DebugText.percent(.0005625));
        assertEquals("<0,0001%", DebugText.percent(.0000001));
        assertEquals("0%", DebugText.percent(0));
        String detail = DebugText.interval(0, .2, .10000002, .10000001);
        assertTrue(detail.contains("10,000002%"));
        assertTrue(detail.contains("10,000001%"));
        assertFalse(DebugText.interval(0, .2, .1, .12345678).contains(label("precise")));
    }

    @Test void onlyAcquisitionReplacesInfection() throws Exception {
        var session = new DebugMonitor.Session();
        var rules = AcquisitionRules.defaults();
        var data = new CompoundTag();
        data.put("cases", new CompoundTag());
        var state = new CompoundTag();
        data.getCompound("cases").put("cold", state);
        session.begin(label("environment"));
        session.result(.2, .1, .05, Condition.COLD, false, "original", rules, state);
        String records = session.records();
        NaturalCases.cancel(data);
        session.begin(label("food"));
        session.skip(label("no_candidates"));
        String roll = "# " + label("roll");
        assertEquals(records.substring(records.indexOf(roll)), session.records().substring(session.records().indexOf(roll)));
        session.admin("Prueba");
        assertTrue(session.records().contains(label("selected") + ": " + DebugText.disease("cold")));
        session.begin(label("complication") + " " + DebugText.disease("cold"));
        session.result(.12, .12, .02, Condition.OTITIS, false, "otra", rules, null);
        String infection = session.records().split("# " + label("infection"))[1];
        assertTrue(infection.contains(label("selected") + ": " + DebugText.disease("cold")));
        assertFalse(infection.contains(label("selected") + ": " + DebugText.disease("otitis")));
        assertTrue(infection.contains("original"));
        assertFalse(new DebugMonitor.Session().records().contains("cold"));
    }
}
