import java.util.*;

public class bukikorova {
    private static final int LENGTH = 4;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Игра 'Быки и коровы'\n");
        System.out.println("Выберите режим:\n1 - Игрок vs Компьютер\n2 - Игрок vs Игрок (две стороны)");
        String mode = scanner.nextLine().trim();

        if (mode.equals("1")) {
            playVsComputer();
        } else if (mode.equals("2")) {
            playPvP();
        } else {
            System.out.println("Неверный выбор. Завершение.");
        }
    }

    // ----- Режим: игрок против компьютера -----
    private static void playVsComputer() {
        String secret = generateSecret();
        System.out.println("Компьютер загадал 4-значное число (цифры не повторяются). Попробуйте отгадать.");
        int attempts = 0;
        while (true) {
            System.out.print("Введите попытку: ");
            String guess = scanner.nextLine().trim();
            if (!isValidGuess(guess)) {
                System.out.println("Ошибка: введите 4 разные цифры (может начинаться с 0). Попробуйте снова.");
                continue;
            }
            attempts++;
            Result r = evaluate(secret, guess);
            if (r.bulls == LENGTH) {
                System.out.printf("Поздравляем — вы угадали число %s за %d попыток!\n", secret, attempts);
                break;
            } else {
                System.out.printf("Быки: %d, Коровы: %d\n", r.bulls, r.cows);
            }
        }
    }

    // ----- Режим: два игрока -----
    private static void playPvP() {
        System.out.println("Режим 2 игрока. Игроки по очереди загадывают и пытаются отгадать числа.");
        System.out.println("Игрок 1, введите своё секретное 4-значное число (цифры не повторяются)." +
                " Просьба: игрок 2 отведите взгляд.");
        String secret1 = readSecretFromPlayer(1);

        System.out.println("Игрок 2, введите своё секретное 4-значное число (цифры не повторяются)." +
                " Просьба: игрок 1 отведите взгляд.");
        String secret2 = readSecretFromPlayer(2);

        // Кто начинает по жребию — попросим выбрать
        System.out.println("Кто начинает? Введите 1 (Игрок 1) или 2 (Игрок 2):");
        int starter = 1;
        try {
            starter = Integer.parseInt(scanner.nextLine().trim());
            if (starter != 1 && starter != 2) starter = 1;
        } catch (Exception e) {
            starter = 1;
        }

        int current = starter; // кто угадывает в данный ход
        int other = 3 - current;
        boolean gameOver = false;
        // сохраняем попытки — не обязательно, но полезно
        int attempts1 = 0, attempts2 = 0;

        while (!gameOver) {
            System.out.printf("Игрок %d, ваша попытка (введите 4-значное число): ", current);
            String guess = scanner.nextLine().trim();
            if (!isValidGuess(guess)) {
                System.out.println("Ошибка: введите 4 разные цифры (может начинаться с 0). Попробуйте снова.");
                continue;
            }

            String target = (current == 1) ? secret2 : secret1; // цель - секрет соперника
            Result r = evaluate(target, guess);

            if (current == 1) attempts1++; else attempts2++;

            if (r.bulls == LENGTH) {
                System.out.printf("Игрок %d угадал число соперника: %s\n", current, target);

                // Если угадавший НЕ начинал игру — он сразу выигрывает
                if (current != starter) {
                    System.out.printf("Игрок %d победил!\n", current);
                    gameOver = true;
                    break;
                } else {
                    // Если угадавший был тем, кто начал — даём последний ход сопернику
                    System.out.println("Угадал игрок, который начинал. Сопернику предоставляется последний шанс угадать.");
                    System.out.printf("Игрок %d, ваш последний шанс: введите попытку: ", other);
                    String lastGuess = scanner.nextLine().trim();
                    if (!isValidGuess(lastGuess)) {
                        System.out.println("Неверная попытка — ход засчитан как неудачный.");
                        System.out.printf("Игрок %d побеждает!\n", current);
                        gameOver = true;
                        break;
                    }
                    Result r2 = evaluate((other == 1) ? secret2 : secret1, lastGuess);
                    if (r2.bulls == LENGTH) {
                        System.out.printf("Игрок %d угадал в последнем шансе — ничья!\n", other);
                    } else {
                        System.out.printf("Игрок %d не угадал. Победитель: Игрок %d\n", other, current);
                    }
                    gameOver = true;
                    break;
                }
            } else {
                System.out.printf("Результат — Быки: %d, Коровы: %d\n", r.bulls, r.cows);
                // ход переходит другому игроку
                int tmp = current; current = other; other = tmp;
            }
        }

        System.out.println("Игра окончена.");
    }

    // ----- Вспомогательные методы -----
    private static String readSecretFromPlayer(int playerNumber) {
        while (true) {
            System.out.printf("Игрок %d (секрет): ", playerNumber);
            String s = scanner.nextLine().trim();
            if (!isValidGuess(s)) {
                System.out.println("Ошибка: секрет должен быть 4-разрядной последовательностью разных цифр (может начинаться с 0). Попробуйте снова.");
            } else {
                return s;
            }
        }
    }

    private static boolean isValidGuess(String s) {
        if (s == null || s.length() != LENGTH) return false;
        for (char c : s.toCharArray()) if (!Character.isDigit(c)) return false;
        boolean[] seen = new boolean[10];
        for (char c : s.toCharArray()) {
            int d = c - '0';
            if (seen[d]) return false;
            seen[d] = true;
        }
        return true;
    }

    private static String generateSecret() {
        List<Character> digits = new ArrayList<>();
        for (char c = '0'; c <= '9'; c++) digits.add(c);
        Collections.shuffle(digits);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) sb.append(digits.get(i));
        return sb.toString();
    }

    private static Result evaluate(String secret, String guess) {
        int bulls = 0, cows = 0;
        for (int i = 0; i < LENGTH; i++) {
            if (guess.charAt(i) == secret.charAt(i)) bulls++;
            else if (secret.indexOf(guess.charAt(i)) >= 0) cows++;
        }
        return new Result(bulls, cows);
    }

    private static class Result {
        int bulls, cows;
        Result(int b, int c) { bulls = b; cows = c; }
    }
}
