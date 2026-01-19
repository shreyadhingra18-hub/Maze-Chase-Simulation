// @author Shreya Dhingra
// @SID 250201677
// @date 7 Dec 2025
// @version Final
// Cat and Mouse Maze Game

import java.util.*;
import java.io.*;

/* ===================== ROOM RECORD ===================== */
class InfoRoom {
    int[] connectedRooms;
    boolean crumbsEaten;
    boolean creamEaten;
    boolean cheesePresent;
    boolean trapRoom;
    boolean safeRoom;
}

/* ===================== MAIN GAME ===================== */
public class Game {

    /* ========== MAIN METHOD ========== */
    public static void main(String[] args) throws IOException {

        final int NOROOMS = 5;

        int mousePos = 1;
        int catPos = 0;
        int mouseScore = 0;
        int turns = 0;

        InfoRoom[] rooms = initialiseRooms(NOROOMS);

        placeSpecialRooms(rooms);
        rulesOfTheGame();

        String catName = inputString("Enter cat's name:");
        String mouseName = inputString("Enter mouse's name:");

        boolean gameOver = false;

        while (!gameOver) {
            turns++;

            mousePos = mouseTurn(mouseName, catName, mousePos, catPos, rooms);
            mouseScore = checkRoom(mousePos, rooms, mouseScore);

            catPos = catTurn(catName, mousePos, catPos, rooms);

            gameOver = checkWin(catPos, mousePos, mouseScore, rooms);
        }

        saveGame(catName, mouseName, mouseScore, turns);
    }

    /* ========== ROOM SETUP ========== */
    public static InfoRoom[] initialiseRooms(int total) {
        InfoRoom[] rooms = new InfoRoom[total];

        for (int i = 0; i < total; i++) {
            rooms[i] = new InfoRoom();
            rooms[i].crumbsEaten = false;
            rooms[i].creamEaten = false;
            rooms[i].cheesePresent = false;
            rooms[i].trapRoom = false;
            rooms[i].safeRoom = false;
            rooms[i].connectedRooms = getConnectedRooms(i);
        }
        return rooms;
    }

    public static void placeSpecialRooms(InfoRoom[] rooms) {
        rooms[2].cheesePresent = true;
        rooms[3].trapRoom = true;
        rooms[4].safeRoom = true;
    }

    /* ========== GAME RULES ========== */
    public static void rulesOfTheGame() {
        System.out.println("\n===== CAT AND MOUSE GAME =====");
        System.out.println("• Mouse searches for cheese.");
        System.out.println("• Cat chases the mouse.");
        System.out.println("• Trap rooms reduce score.");
        System.out.println("• Safe rooms protect the mouse.");
        System.out.println("• Cheese OR score ≥ 30 wins the game.\n");
    }

    /* ========== MOUSE TURN ========== */
    public static int mouseTurn(String mouse, String cat, int mousePos, int catPos, InfoRoom[] rooms) {
        System.out.println(mouse + " is in room " + mousePos);
        System.out.println(cat + " is in room " + catPos);

        System.out.print("Connected rooms: ");
        for (int r : rooms[mousePos].connectedRooms) {
            System.out.print(r + " ");
        }
        System.out.println();

        int nextRoom;
        while (true) {
            nextRoom = inputInt("Choose a connected room:");
            for (int r : rooms[mousePos].connectedRooms) {
                if (r == nextRoom) {
                    return nextRoom;
                }
            }
            System.out.println("Invalid room. Try again.");
        }
    }

    /* ========== CAT TURN (SMART CAT) ========== */
    public static int catTurn(String cat, int mousePos, int catPos, InfoRoom[] rooms) {
        for (int r : rooms[catPos].connectedRooms) {
            if (r == mousePos && !rooms[r].safeRoom) {
                System.out.println(cat + " chased the mouse!");
                return mousePos;
            }
        }

        int dice = (int)(Math.random() * 2);
        int newPos = rooms[catPos].connectedRooms[dice];
        System.out.println(cat + " moved to room " + newPos);
        return newPos;
    }

    /* ========== CHECK ROOM CONTENT ========== */
    public static int checkRoom(int mousePos, InfoRoom[] rooms, int score) {
        if (!rooms[mousePos].crumbsEaten) {
            score += 5;
            rooms[mousePos].crumbsEaten = true;
            System.out.println("Mouse found crumbs! +5");
        }

        if (!rooms[mousePos].creamEaten) {
            score += 10;
            rooms[mousePos].creamEaten = true;
            System.out.println("Mouse found cream! +10");
        }

        if (rooms[mousePos].trapRoom) {
            score -= 5;
            System.out.println("Trap room! -5");
        }

        if (rooms[mousePos].cheesePresent) {
            System.out.println("CHEESE FOUND!");
        }

        System.out.println("Current score: " + score);
        return score;
    }

    /* ========== WIN CONDITIONS ========== */
    public static boolean checkWin(int catPos, int mousePos, int score, InfoRoom[] rooms) {
        if (catPos == mousePos && !rooms[mousePos].safeRoom) {
            System.out.println("\nCAT WINS! Mouse caught.");
            return true;
        }

        if (rooms[mousePos].cheesePresent || score >= 30) {
            System.out.println("\nMOUSE WINS!");
            return true;
        }
        return false;
    }

    /* ========== CONNECTED ROOMS ========== */
    public static int[] getConnectedRooms(int room) {
        if (room == 0) return new int[]{1,2};
        if (room == 1) return new int[]{0,3};
        if (room == 2) return new int[]{0,4};
        if (room == 3) return new int[]{1,4};
        return new int[]{2,3};
    }

    /* ========== SAVE GAME ========== */
    public static void saveGame(String cat, String mouse, int score, int turns) throws IOException {
        PrintWriter out = new PrintWriter(new FileWriter("gameresults.csv", true));
        out.println(cat + "," + mouse + "," + score + "," + turns);
        out.close();
        System.out.println("Game saved successfully.");
    }

    /* ========== INPUT METHODS ========== */
    public static int inputInt(String msg) {
        return Integer.parseInt(inputString(msg));
    }

    public static String inputString(String msg) {
        Scanner sc = new Scanner(System.in);
        System.out.println(msg);
        return sc.nextLine();
    }
}
