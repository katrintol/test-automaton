package automaton;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

class TestAutomatonTest {
    private final TestAutomaton automaton = new TestAutomaton();
    private final NaiveTestAutomaton naive = new NaiveTestAutomaton();

    // ---------- Завдання 2: функціональні кейси ----------

    /** Слово TEST є в рядку - результат F. */
    @ParameterizedTest(name = "\"{0}\" -> F")
    @ValueSource(strings = {
            "TEST", "abcTESTabc", "TESTabc", "abcTEST", "TESTTEST", "123TEST456", "TEST TEST", "xxTESTxx"})
    void shouldReachFinalStateWhenWordPresent(String input) {
        Assertions.assertEquals(State.F, automaton.run(input));
    }

    /** Слова TEST немає - автомат закінчує у проміжному стані (залежно від кінця рядка). */
    @ParameterizedTest(name = "\"{0}\" -> {1}")
    @MethodSource("notFoundCases")
    void shouldReturnIntermediateStateWhenWordAbsent(String input, State expected) {
        Assertions.assertEquals(expected, automaton.run(input));
    }

    static Stream<Arguments> notFoundCases() {
        return Stream.of(
                Arguments.of("", State.S),            // порожній рядок
                Arguments.of("abc", State.S),         // жодного збігу
                Arguments.of("T", State.S1),
                Arguments.of("abcT", State.S1),
                Arguments.of("TE", State.S2),
                Arguments.of("abcTE", State.S2),
                Arguments.of("TES", State.S3),
                Arguments.of("abcTES", State.S3),
                Arguments.of("TEXT", State.S),        // зламалось на 3-му символі
                Arguments.of("TESX", State.S),        // зламалось на 4-му символі
                Arguments.of("TXST", State.S),
                Arguments.of("test", State.S),        // регістр важливий
                Arguments.of("T E S T", State.S),     // пробіли між літерами
                Arguments.of("EST", State.S),
                Arguments.of("\u0422EST", State.S)    // перша літера кирилична "Т" (U+0422), а не латинська T
        );
    }

    /** Усі переходи з діаграми: (стан, символ) -> наступний стан. */
    @ParameterizedTest(name = "{0} + ''{1}'' -> {2}")
    @MethodSource("transitions")
    void shouldFollowDiagramTransitions(State from, char symbol, State expected) {
        Assertions.assertEquals(expected, automaton.step(from, symbol));
    }

    static Stream<Arguments> transitions() {
        return Stream.of(
                Arguments.of(State.S, 'T', State.S1),
                Arguments.of(State.S, 'x', State.S),
                Arguments.of(State.S1, 'E', State.S2),
                Arguments.of(State.S1, 'x', State.S),
                Arguments.of(State.S2, 'S', State.S3),
                Arguments.of(State.S2, 'x', State.S),
                Arguments.of(State.S3, 'T', State.F),
                Arguments.of(State.S3, 'x', State.S),
                Arguments.of(State.F, 'T', State.F),
                Arguments.of(State.F, 'x', State.F),
                Arguments.of(State.F, '*', State.F)
        );
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectNull(String input) {
        Assertions.assertThrows(IllegalArgumentException.class, () -> automaton.run(input));
    }

    @Test
    void stateLabelsShouldMatchDiagram() {
        Assertions.assertEquals("S", State.S.toString());
        Assertions.assertEquals("1", State.S1.toString());
        Assertions.assertEquals("3", State.S3.toString());
        Assertions.assertEquals("F", State.F.toString());
    }

    // ---------- Завдання 3*: рядки, на яких перша версія помилялась ----------

    /** Рядки зі словом TEST, де символ T, що "зламав" збіг, є початком справжнього слова. */
    static Stream<String> tricky() {
        return Stream.of("TTEST", "TETEST", "abcTTESTabc", "xTETESTx", "TTTTEST");
    }

    @ParameterizedTest(name = "виправлена версія: \"{0}\" -> F")
    @MethodSource("tricky")
    void fixedAutomatonShouldFindWordAfterFalseStart(String input) {
        Assertions.assertEquals(State.F, automaton.run(input));
    }

    @ParameterizedTest(name = "перша версія НЕ знаходить: \"{0}\"")
    @MethodSource("tricky")
    void naiveAutomatonMissesWordAfterFalseStart(String input) {
        Assertions.assertNotEquals(State.F, naive.run(input), "Перша версія мала помилятись на цьому рядку");
    }

    @ParameterizedTest(name = "символ T у стані {0}")
    @ValueSource(strings = {"S1", "S2", "S3"})
    void tShouldRestartMatchFromIntermediateStates(String stateName) {
        State from = State.valueOf(stateName);
        // у стані 3 символ T веде у F, тому перевіряємо лише стани 1 і 2
        State expected = from == State.S3 ? State.F : State.S1;
        Assertions.assertEquals(expected, automaton.step(from, 'T'));
    }
}
