package dbloader;

import java.util.List;
import java.util.Locale;

@FunctionalInterface
public interface Transformer {
    MatchRecord transform(MatchRecord record);

    static Transformer upperCase() {
        return record -> MatchRecord.of(
                record.whitePlayer().toUpperCase(Locale.ROOT),
                record.blackPlayer().toUpperCase(Locale.ROOT),
                record.whiteRating(),
                record.blackRating(),
                record.moveCount(),
                record.playedAt());
    }

    default List<MatchRecord> transformAll(List<MatchRecord> chunk) {
        return chunk.stream().map(this::transform).toList();
    }
}
