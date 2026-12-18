package automaton;

/**
 * Перша версія автомата - точно за діаграмою: будь-який "невірний" символ повертає в стан S.
 * Має помилку (див. завдання 3*): символ, що порушив послідовність, може бути початком нового
 * слова "TEST", але ця версія його ігнорує. Наприклад, "TTEST" або "TETEST" не розпізнаються.
 */
public class NaiveTestAutomaton {

    public State step(State state, char c) {
        return switch (state) {
            case S -> c == 'T' ? State.S1 : State.S;
            case S1 -> c == 'E' ? State.S2 : State.S;
            case S2 -> c == 'S' ? State.S3 : State.S;
            case S3 -> c == 'T' ? State.F : State.S;
            case F -> State.F;
        };
    }

    public State run(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Рядок не може бути null");
        }
        State state = State.S;
        for (char c : input.toCharArray()) {
            state = step(state, c);
        }
        return state;
    }
}
