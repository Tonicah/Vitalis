package es.tonicah.vitalis;

enum Condition {
    SWAMP("swamp", "Fiebre del pantano", "Velocidad al caminar"),
    SCULK("sculk", "Corrupción de Sculk", "Velocidad de minado"),
    END("end", "Cristalización del End", "Velocidad de ataque");

    static final int DURATION = 135 * 20;
    final String id, title, symptom;

    Condition(String id, String title, String symptom) {
        this.id = id;
        this.title = title;
        this.symptom = symptom;
    }

    static Condition fromId(String id) {
        for (Condition condition : values()) if (condition.id.equals(id)) return condition;
        return null;
    }

    enum Phase {
        EARLY("Inicio", 10), PEAK("Fase aguda", 30), RECOVERY("Recuperación", 5);
        final String label;
        final int penalty;
        Phase(String label, int penalty) {
            this.label = label;
            this.penalty = penalty;
        }
    }

    static Phase phase(int remaining) {
        if (remaining <= 0 || remaining > DURATION) return null;
        if (remaining > 90 * 20) return Phase.EARLY;
        if (remaining > 30 * 20) return Phase.PEAK;
        return Phase.RECOVERY;
    }
}
