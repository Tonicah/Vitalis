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

    @Test void foodRiskUsesIndependentThresholds() {
        assertEquals(label("low"), DebugText.foodRisk(.001));
        assertEquals(label("medium"), DebugText.foodRisk(.02));
        assertEquals(label("medium"), DebugText.foodRisk(.04));
        assertEquals(label("high"), DebugText.foodRisk(.05));
        assertEquals(label("high"), DebugText.foodRisk(.08));
        assertEquals(label("critical"), DebugText.foodRisk(.15));
        assertEquals(label("critical"), DebugText.foodRisk(.8));
    }

    @Test void complicationLabelsAndTestImmunityKeepHistory() throws Exception {
        assertEquals(label("complication") + ": " + DebugText.disease("sinusitis"), DebugText.complication("sinusitis", false));
        var active = DebugLine.styled(DebugText.complication("sinusitis", false));
        assertEquals(0xD5A2FF, active.getSiblings().getLast().getStyle().getColor().getValue());
        var resolved = DebugLine.styled(DebugText.complication("sinusitis", true));
        assertEquals(0x999EA9, resolved.getSiblings().getLast().getStyle().getColor().getValue());
        var session = new DebugMonitor.Session();
        session.begin(label("food"));
        session.result(.8, .8, .01, Condition.GASTROENTERITIS, false, "test", AcquisitionRules.defaults(), null, true);
        assertTrue(session.records().contains(label("test_immunity")));
        assertTrue(session.records().contains(label("positive")));
        assertTrue(session.records().contains("# " + label("infection") + "\n" + label("na")));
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
        session.foodRule("example:food", new FoodRules.Match("example:food", 0, "food_custom", false, 0));
        session.skip(label("zero"));
        session.begin(label("food"));
        session.foodRule("example:other", null);
        session.skip(label("no_rule"));
        session.begin(label("food"));
        session.skip(label("no_candidates"));
        String roll = "# " + label("roll");
        assertEquals(records.substring(records.indexOf(roll)), session.records().substring(session.records().indexOf(roll)));
        session.admin("Prueba");
        assertTrue(session.records().contains(label("selected") + ": " + DebugText.disease("cold")));
        session.begin(label("complication") + " " + DebugText.disease("cold"));
        session.result(.12, .12, .02, Condition.OTITIS, false, "otra", rules, null);
        String prior = session.records().split("# " + label("infection"))[1];
        session.begin(label("food"));
        session.result(.8, .8, .01, Condition.GASTROENTERITIS, false, "blocked", rules, null, true);
        assertTrue(session.records().contains(label("test_immunity")));
        String infection = session.records().split("# " + label("infection"))[1];
        String details = "# " + label("roll_details") + "\n\n";
        assertTrue(prior.contains(details + "otra"));
        assertEquals(prior.replace(details + "otra", details + "blocked"), infection);
        assertTrue(infection.contains(label("selected") + ": " + DebugText.disease("cold")));
        assertFalse(infection.contains(label("selected") + ": " + DebugText.disease("otitis")));
        assertTrue(infection.contains("original"));
        assertFalse(new DebugMonitor.Session().records().contains("cold"));
    }
}
