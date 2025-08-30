import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static ao.com.game.util.BoardTemplate.BOARD_TEMPLATE;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ao.com.game.model.Board;
import ao.com.game.model.Space;

public class App {

    private final static Scanner reader = new Scanner(System.in);
    private static Board board;
    private final static int BOARD_LIMIT = 9;
    public static void main(String[] args) throws Exception {
        final var positions = Stream.of(args)
              .collect(Collectors.toMap(
                k -> k.split(";")[0], 
                v -> v.split(";")[1]
                ));


        var option = -1;

        while (true) {
            System.out.println("Escolha uma opção:");
            System.out.println("1 - Iniciar um novo jogo");
            System.out.println("2 - Colocar um novo número");
            System.out.println("3 - Remover um número");
            System.out.println("4 - Visualizar o jogo atual");
            System.out.println("5 - Verificar o status do jogo");
            System.out.println("6 - Limpar jogo");
            System.out.println("7 - Finalizar o jogo");
            System.out.println("8 - Sair");
            option = reader.nextInt();
            reader.nextLine();

            switch (option) {
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();       
                case 7 -> endGame();       
                case 8 -> System.exit(0);       
                default-> System.out.println("Opção inválida!");
            }

        }
    }
    private static void startGame(final Map<String, String> positions) {
        
        if (nonNull(board)) {
            System.out.println("The game already started.");
            return;
        }

        List<List<Space>> spaces = new ArrayList<>();
        for (int i = 0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for (int j = 0; j < BOARD_LIMIT; j++) {
                var positionConfig = positions.get("%s,%s".formatted(i, j));
                var expectedValue = Integer.parseInt(positionConfig.split(",")[0]);
                var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
                var currentSpace = new Space(expectedValue, fixed);
                spaces.get(i).add(currentSpace);
            }
        }
        board = new Board(spaces);
        System.out.println("\033[1;32mGaming...\033[0m");
    }

    private static void inputNumber() {
        
     if (isNull(board)) {
        System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
        return;
     }

     System.out.println("Informe a coluna em que o número será inserido:");
     var col = runUntilGetValidNumber(0, 8);
     System.out.println("Informe a linha em que o número será inserido:");
     var row = runUntilGetValidNumber(0, 8);
     System.out.printf("Informe o número que vai entrar na posição[%s,%s]\n",col, row);
     var value = runUntilGetValidNumber(1, 9);
     if (!board.changeValue(col, row, value)) {
        System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
     }   
    }

    private static void removeNumber() {
        if (isNull(board)) {
            System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
            return;
        }

        System.out.println("Enter the column:");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Enter the row:");
        var row = runUntilGetValidNumber(0, 8);
        System.out.println("Enter the value to remove:");
        var valueToRemove = runUntilGetValidNumber(1, 9);
        if (!board.clearValue(col, row)) {
            System.out.println("Error...\n you are trying to remove a fixed value.");
        }
        
    }

    private static void showCurrentGame() {
        if (!nonNull(board)) {
            System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
            return;
        }

        var args = new Object[81];
        var argPos = 0;

        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (var col : board.getSpaces()) {
                args[argPos++] = " " + ((isNull(col.get(i).getCurrentValue())) ? " " : col.get(i).getCurrentValue());
            }
        }
        System.out.println("Seu jogo se encontra da seguinte forma:");
        System.out.printf((BOARD_TEMPLATE) + "\n", args);
        
    }

    private static void showGameStatus() {
        if (isNull(board)) {
            System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
            return;
        }
        System.out.println("The game's status is: "+board.getStatus().getLabel());   
        if (board.hasError()) {
            System.out.println("\033[1;35mThere are errors in the game.\033[0m");
        } else {
            System.out.println("\033[1;31mThere aren't errors in the game.\033[0m");
        }
        
    }

    private static void clearGame() {
        if (isNull(board)) {
            System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
            return;
        }

        System.out.println("\033[1;31mAre you sure you want clear all your progress in the game?\033[0m");
        var answer = reader.nextLine();

        while (!answer.equalsIgnoreCase("yes") && !answer.equalsIgnoreCase("no")) {
            System.out.println("Insert 'yes or no'.");
            answer = reader.nextLine();
        }

        if (answer.equalsIgnoreCase("yes")) board.reset();
    }

    private static void endGame() {
        if (isNull(board)) {
            System.out.println("\033[1;33mThe game was not initialized yet.\033[0m");
            return;
        }

        System.out.println("\033[1;34mAre you sure, do you want to finish the game?\033[0m");
        var answer = reader.nextLine();

        while (!answer.equalsIgnoreCase("yes") && !answer.equalsIgnoreCase("no")) {
            System.out.println("Choose an option 'yes or no'.");
            answer = reader.nextLine();
        }

        if (answer.equalsIgnoreCase("yes")) {
            if (board.gameIsFinished()) {
                System.out.println("COngratulations.");
                showCurrentGame();
                board = null;
            } else if(board.hasError()) {
                System.out.println("\033[1;32mYou can't finnish you have errors in the game.\033[0m");
            } else {
                System.out.println("\033[1;35mPlease verify if you already fill all spaces in the board.\033[0m");
            }
        }
        
    }

    private static int runUntilGetValidNumber(final int min, final int max) {
        var current = reader.nextInt();

        while (current < min || current > max) {
            System.out.printf("Informe um número entre %s e %s\n", min, max);
            current = reader.nextInt();
        }
        return current;
    }

}

