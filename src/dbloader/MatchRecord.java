package dbloader;

import java.time.LocalDate;

public interface MatchRecord {
    String whitePlayer();

    String blackPlayer();

    int whiteRating();

    int blackRating();

    int moveCount();

    LocalDate playedAt();

    static MatchRecord of(String whitePlayer, String blackPlayer,
                          int whiteRating, int blackRating,
                          int moveCount, LocalDate playedAt) {
        return new MatchRecord() {
            @Override
            public String whitePlayer() {
                return whitePlayer;
            }

            @Override
            public String blackPlayer() {
                return blackPlayer;
            }

            @Override
            public int whiteRating() {
                return whiteRating;
            }

            @Override
            public int blackRating() {
                return blackRating;
            }

            @Override
            public int moveCount() {
                return moveCount;
            }

            @Override
            public LocalDate playedAt() {
                return playedAt;
            }
        };
    }
}
