package automaton;

/**
 * Скінчений автомат для пошуку слова "TEST" у рядку (виправлена версія).
 * <p>
 * Виправлення: якщо символ не підходить для продовження слова, але це символ 'T',
 * він може бути початком нового слова, тому автомат переходить у стан 1, а не в S.
 */
public class TestAutomaton {

    public State step(State state, char c) {
        return switch (state) {
            case S -> c == 'T' ? State.S1 : State.S;
            case S1 -> c == 'E' ? State.S2 : restart(c);
            case S2 -> c == 'S' ? State.S3 : restart(c);
            case S3 -> c == 'T' ? State.F : restart(c);
            case F -> State.F;   // слово вже знайдено - залишаємось у F
        };
    }

    /** Перехід при "невірному" символі: 'T' починає слово заново, будь-що інше - повернення в S. */
    private State restart(char c) {
        return c == 'T' ? State.S1 : State.S;
    }

    /** Обробляє рядок символ за символом і повертає кінцевий стан. */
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
