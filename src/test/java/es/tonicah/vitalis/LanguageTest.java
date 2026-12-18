package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class LanguageTest {
    private static final Pattern PARAMETERS = Pattern.compile("%(?:[0-9]+\\$)?s|%%");

    private JsonObject language(String locale) throws Exception {
        try (var stream = getClass().getResourceAsStream("/assets/vitalis/lang/" + locale + ".json")) {
            assertNotNull(stream);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private List<String> parameters(JsonObject language, String key) {
        String text = language.get(key).getAsString();
        assertFalse(text.isBlank(), key);
        assertFalse(PARAMETERS.matcher(text).replaceAll("").contains("%"), key);
        return PARAMETERS.matcher(text).results().map(MatchResult::group).sorted().toList();
    }

    @Test void sameKeysAndArgumentsInBothLocales() throws Exception {
        var spanish = language("es_es");
        var english = language("en_us");
        assertEquals(spanish.keySet(), english.keySet());
        for (String key : spanish.keySet()) assertEquals(parameters(spanish, key), parameters(english, key), key);
        for (var phase : Condition.Phase.values()) assertTrue(spanish.has(phase.key()));
    }

    @Test void onlyMarkedDiseasesBecomeColoredTranslationComponents() throws Exception {
        var spanish = language("es_es");
        var english = language("en_us");
        for (Condition disease : Condition.values()) {
            String id = disease.id;
            String key = "effect.vitalis." + id;
            assertSame(disease, Condition.fromId(id));
            var message = NaturalDiseaseEvents.deathMessage(net.minecraft.network.chat.Component.literal("Tonicah"), disease);
            var contents = assertInstanceOf(TranslatableContents.class, message.getContents());
            assertEquals("death.attack.vitalis.disease", contents.getKey());
            assertTrue(spanish.has(contents.getKey()));
            assertEquals(Condition.display(id), contents.getArgs()[1]);
            assertTrue(spanish.has(key) && english.has(key));
            assertEquals(key, assertInstanceOf(TranslatableContents.class, Condition.display(id).getContents()).getKey());
            var row = DebugLine.styled("minecraft:cold " + DebugText.disease(id) + " 42%");
            assertEquals("minecraft:cold ", row.getSiblings().getFirst().getString());
            var name = row.getSiblings().get(1);
            assertEquals(key, assertInstanceOf(TranslatableContents.class, name.getContents()).getKey());
            assertEquals(0xD5A2FF, name.getStyle().getColor().getValue());
            assertEquals(0x75CAFF, row.getSiblings().get(3).getStyle().getColor().getValue());
        }
        assertEquals("Resfriado común", spanish.get("effect.vitalis.cold").getAsString());
        assertEquals("Common cold", english.get("effect.vitalis.cold").getAsString());
    }

    @Test void monitorKeepsColorsAndNeverCutsThroughProgress() {
        var low = DebugLine.styled(DebugText.label("low")).getSiblings().getFirst();
        var critical = DebugLine.styled(DebugText.label("critical")).getSiblings().getFirst();
        assertEquals(0x7BE39D, low.getStyle().getColor().getValue());
        assertEquals(0xFF6464, critical.getStyle().getColor().getValue());
        var out = new StringBuilder("x".repeat(31997)).append("\nA\t1/20");
        assertEquals("x".repeat(31997), DebugText.bounded(out));
        assertEquals("A\t1/20", DebugText.bounded(new StringBuilder("A\t1/20")));
    }

    private CommandSourceStack operator(int level) {
        return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, level, "test",
                Component.empty(), null, null);
    }

    @Test void englishTreeRequiresOperatorAndKeepsImmunityBounds() {
        var root = NaturalDiseaseEvents.commandTree().build();
        assertEquals("vitalis", root.getName());
        assertFalse(root.canUse(operator(1)));
        assertTrue(root.canUse(operator(2)));
        assertEquals(Set.of("infect", "cure", "status", "immunity", "recover", "complication", "testimmunity"),
                root.getChildren().stream().map(node -> node.getName()).collect(Collectors.toSet()));
        for (var child : root.getChildren()) assertNotNull(child.getChild("player"));
        var seconds = root.getChild("immunity").getChild("player").getChild("disease").getChild("seconds");
        var type = assertInstanceOf(IntegerArgumentType.class, ((ArgumentCommandNode<?, ?>) seconds).getType());
        assertEquals(0, type.getMinimum());
        assertEquals(604800, type.getMaximum());
        var immunity = root.getChild("testimmunity").getChild("player").getChild("enabled");
        assertInstanceOf(com.mojang.brigadier.arguments.BoolArgumentType.class, ((ArgumentCommandNode<?, ?>) immunity).getType());
        assertNotNull(immunity.getCommand());
        var recover = root.getChild("recover").getChild("player");
        assertNotNull(recover.getCommand());
        assertNotNull(recover.getChild("disease").getCommand());
    }

    @Test void englishPhaseSuggestionsAndDiseaseIds() {
        var disease = NaturalDiseaseEvents.infectionArguments().build();
        var phase = disease.getChild("seconds").getChild("grade").getChild("phase");
        assertEquals(Set.of("acute", "initial", "incubation"), suggestions(phase));
        assertEquals(java.util.Arrays.stream(Condition.values()).map(c -> c.id).collect(Collectors.toSet()), suggestions(disease));
        assertEquals(NaturalCases.StartPhase.ACUTE, NaturalDiseaseEvents.parsePhase("acute"));
        assertEquals(NaturalCases.StartPhase.INITIAL, NaturalDiseaseEvents.parsePhase("initial"));
        assertEquals(NaturalCases.StartPhase.INCUBATION, NaturalDiseaseEvents.parsePhase("incubation"));
        assertThrows(IllegalArgumentException.class, () -> NaturalDiseaseEvents.parsePhase("agudo"));
        assertThrows(IllegalArgumentException.class, () -> NaturalDiseaseEvents.parsePhase("unknown"));
    }

    private Set<String> suggestions(com.mojang.brigadier.tree.CommandNode<CommandSourceStack> argument) {
        try {
            return argument.listSuggestions(null, new SuggestionsBuilder("", 0)).join().getList().stream()
                    .map(s -> s.getText()).collect(Collectors.toSet());
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
            throw new AssertionError(error);
        }
    }
}
