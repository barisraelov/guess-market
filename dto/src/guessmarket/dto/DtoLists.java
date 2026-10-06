package guessmarket.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class DtoLists {

    private DtoLists() {
    }

    static <T> List<T> copy(List<T> source) {
        if (source == null) {
            return List.of();
        }
        return Collections.unmodifiableList(new ArrayList<>(source));
    }

    static <T> List<T> view(List<T> source) {
        if (source == null) {
            return List.of();
        }
        return Collections.unmodifiableList(source);
    }
}
