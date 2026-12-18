package automaton;

/** Стани автомата з діаграми: S, 1, 2, 3, F. */
public enum State {
    S("S"),   // початковий стан
    S1("1"),  // прийнято "T"
    S2("2"),  // прийнято "TE"
    S3("3"),  // прийнято "TES"
    F("F");   // знайдено "TEST"

    private final String label;

    State(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
