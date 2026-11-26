package com.louisagareiss;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * 4x4-Sodoku. Vorgegebene Klasse aus der Aufgabenstellung,
 * ergaenzt um trySetValue() und solved().
 */
public class Sodoku4x4 {
    final int columns = 4;
    final int rows = 4;
    int board[][] = new int[rows][columns];
    Random random;

    public Sodoku4x4() {
        random = new Random();
        fillEntry(board, 0, 0);
    }

    /* rekursive Methode mit Backtracking; erzeugt loesbares Sodoku */
    private boolean fillEntry(int[][] board, int row, int col) {
        if (row == rows) return true;
        var candidates = new ArrayList<Integer>(Arrays.asList(1, 2, 3, 4));
        while (candidates.size() > 0) {
            int index = random.nextInt(candidates.size());
            int nextTry = candidates.get(index);
            if (availableInRow(board, row, nextTry) &&
                    availableInColumn(board, col, nextTry) &&
                    availableInBox(board, row, col, nextTry)) {
                board[row][col] = nextTry;
                if (fillEntry(board, col == 3 ? row + 1 : row, (col + 1) % 4))
                    return true;
            }
            candidates.remove(index);
        }
        board[row][col] = 0; // verwerfe Wahl fuer dieses Feld
        return false;
    }

    private boolean availableInRow(int[][] board, int row, int num) {
        for (int i = 0; i < columns; i++) {
            if (num == board[row][i]) return false;
        }
        return true;
    }

    private boolean availableInColumn(int[][] board, int col, int num) {
        for (int i = 0; i < rows; i++) {
            if (num == board[i][col]) return false;
        }
        return true;
    }

    private boolean availableInBox(int[][] board, int row, int col, int num) {
        row = row > 1 ? 2 : 0;
        col = col > 1 ? 2 : 0;
        for (int y = row; y < row + 2; y++) {
            for (int x = col; x < col + 2; x++) {
                if (num == board[y][x]) return false;
            }
        }
        return true;
    }

    public int getValue(int row, int col) {
        return board[row][col];
    }

    public void clearValue(int row, int col) {
        board[row][col] = 0;
    }

    public void clearRandomFields(int howmany) {
        var candidates = new ArrayList<Integer>(
                Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15));
        for (int i = 0; i < howmany; i++) {
            int index = random.nextInt(candidates.size());
            int indexToRemove = candidates.get(index);
            int row = indexToRemove / columns;
            int col = indexToRemove - row * 4;
            board[row][col] = 0;
            candidates.remove(index);
        }
    }

    /**
     * Setzt num in das Feld (row, col), sofern dadurch keine Sodoku-Regel verletzt wird.
     * Der bisherige Wert des Feldes zaehlt dabei nicht als Konflikt.
     *
     * @return true, wenn der Wert uebernommen wurde
     */
    public boolean trySetValue(int row, int col, int num) {
        int old = board[row][col];
        board[row][col] = 0;
        if (availableInRow(board, row, num) &&
                availableInColumn(board, col, num) &&
                availableInBox(board, row, col, num)) {
            board[row][col] = num;
            return true;
        }
        board[row][col] = old;
        return false;
    }

    /** Das Sodoku ist geloest, wenn es keine Null-Werte mehr enthaelt. */
    public boolean solved() {
        for (int[] row : board) {
            for (int value : row) {
                if (value == 0) return false;
            }
        }
        return true;
    }

    /** Flache Kopie des Spielfelds (zeilenweise), z. B. zum Speichern des Zustands. */
    public int[] toArray() {
        int[] result = new int[rows * columns];
        for (int row = 0; row < rows; row++) {
            System.arraycopy(board[row], 0, result, row * columns, columns);
        }
        return result;
    }

    /** Stellt ein mit toArray() gespeichertes Spielfeld wieder her. */
    public void fromArray(int[] values) {
        for (int row = 0; row < rows; row++) {
            System.arraycopy(values, row * columns, board[row], 0, columns);
        }
    }

    @Override
    public String toString() {
        String result = "+-------+\n";
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                result += "|" + board[row][col];
            }
            result += "|\n";
        }
        result += "+-------+\n";
        return result;
    }
}
