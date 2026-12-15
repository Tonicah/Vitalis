package es.tonicah.vitalis;

import java.util.List;

enum Symptom {
    SNEEZE, SNIFF, COUGH, DEEP_COUGH, BREATH, WHEEZE, GASP, SHIVER, SIGH,
    PULSE, RING, MUFFLE, STOMACH, RETCH, SCRATCH, RUB, JOINT, CRYSTAL, ECHO;

    boolean privateSound() {
        return this == PULSE || this == RING || this == MUFFLE || this == ECHO;
    }

    static List<Symptom> profile(Condition c) {
        return switch (c) {
            case SWAMP -> List.of(SHIVER, SIGH);
            case SCULK -> List.of(ECHO, PULSE);
            case END -> List.of(CRYSTAL, JOINT);
            case COLD -> List.of(SNEEZE, SNIFF, COUGH);
            case FLU -> List.of(COUGH, SHIVER, SNIFF);
            case BRONCHITIS -> List.of(DEEP_COUGH, COUGH, WHEEZE);
            case PNEUMONIA -> List.of(BREATH, DEEP_COUGH, GASP);
            case ASTHMA -> List.of(WHEEZE, BREATH);
            case SINUSITIS -> List.of(SNIFF, SNEEZE);
            case OTITIS -> List.of(MUFFLE, RING);
            case CONJUNCTIVITIS -> List.of(RUB, SNIFF);
            case MIGRAINE -> List.of(PULSE, SIGH);
            case MENIERE -> List.of(RING, MUFFLE, SIGH);
            case GASTROENTERITIS -> List.of(STOMACH, GASP, RETCH);
            case APPENDICITIS -> List.of(GASP, SIGH, PULSE);
            case STONES -> List.of(GASP, BREATH);
            case ANEMIA -> List.of(SIGH, PULSE, BREATH);
            case HYPOTHYROIDISM -> List.of(SHIVER, BREATH);
            case ARTHRITIS -> List.of(JOINT, RUB);
            case GOUT -> List.of(JOINT, GASP);
            case CHICKENPOX -> List.of(SCRATCH, RUB);
            case SHINGLES -> List.of(RUB, GASP, SCRATCH);
            case MALARIA -> List.of(SHIVER, PULSE, GASP);
            case FLU1918 -> List.of(DEEP_COUGH, SHIVER, BREATH);
            case PLAGUE -> List.of(GASP, SHIVER, PULSE);
            case COVID -> List.of(COUGH, BREATH, SIGH);
        };
    }

    static List<Symptom> active(Condition c, int remaining, int roll) {
        if (c.factor(remaining, roll) == 0) return List.of();
        return profile(c.complication(roll) && remaining <= 1200 ? Condition.PNEUMONIA : c);
    }

    static int pauseSeconds(Condition.Phase phase, int jitter) {
        return jitter + switch (phase) {
            case EARLY -> 13;
            case PEAK -> 9;
            case RECOVERY -> 20;
        };
    }
}
