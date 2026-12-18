package automaton;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        TestAutomaton automaton = new TestAutomaton();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Введіть рядок (q - вихід):");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.equals("q")) {
                break;
            }
            State result = automaton.run(line);
            System.out.println("\"" + line + "\" -> " + result
                    + (result == State.F ? "  (слово TEST знайдено)" : ""));
            System.out.println("\nВведіть рядок (q - вихід):");
        }
    }
}
