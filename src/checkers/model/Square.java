package checkers.model;

import java.util.Objects;

public final class Square {
    public static final int SIZE = 8;

    private static final Square[][] VALUES = new Square[SIZE][SIZE];

    static {
        for (int file = 0; file < SIZE; file++) {
            for (int rank = 0; rank < SIZE; rank++) {
                VALUES[file][rank] = new Square(file, rank);
            }
        }
    }

    private final int file;
    private final int rank;

    private Square(int file, int rank) {
        this.file = file;
        this.rank = rank;
    }

    public static boolean valid(int file, int rank) {
        return file >= 0 && file < SIZE && rank >= 0 && rank < SIZE;
    }

    public static Square at(int file, int rank) {
        if (!valid(file, rank)) {
            throw new IllegalArgumentException("Клетка вне доски: " + file + "," + rank);
        }
        return VALUES[file][rank];
    }

    public static Square parse(String notation) {
        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Ожидалась клетка вида e2, получено: " + notation);
        }
        int file = notation.charAt(0) - 'a';
        int rank = notation.charAt(1) - '1';
        if (!valid(file, rank)) {
            throw new IllegalArgumentException("Некорректная клетка: " + notation);
        }
        return at(file, rank);
    }

    public int file() {
        return file;
    }

    public int rank() {
        return rank;
    }

    public boolean isDark() {
        return (file + rank) % 2 == 0;
    }

    public Square step(int fileDelta, int rankDelta) {
        int nextFile = file + fileDelta;
        int nextRank = rank + rankDelta;
        return valid(nextFile, nextRank) ? at(nextFile, nextRank) : null;
    }

    public String notation() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Square other)) {
            return false;
        }
        return file == other.file && rank == other.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(file, rank);
    }

    @Override
    public String toString() {
        return notation();
    }
}
