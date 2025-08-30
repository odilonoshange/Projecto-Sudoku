package ao.com.game.model;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static ao.com.game.model.GameStatusEnum.COMPLETED;
import static ao.com.game.model.GameStatusEnum.INCOMPLETE;
import static ao.com.game.model.GameStatusEnum.NON_STARTED;

import java.util.Collection;
import java.util.List;

public class Board {
    private final List<List<Space>> spaces;

    public Board(List<List<Space>> spaces) {
        this.spaces = spaces;
    }

    public List<List<Space>> getSpaces() {
        return spaces;
    }

    public GameStatusEnum getStatus() {
        if (spaces.stream()
              .flatMap(Collection::stream)
              .noneMatch(s -> !s.isFixed() && nonNull(s.getCurrentValue()))) {
               return NON_STARTED; 
              }

        return spaces.stream()
              .flatMap(Collection::stream)
              .anyMatch(s -> isNull(s.getCurrentValue())) ? INCOMPLETE : COMPLETED;
    }

    public boolean hasError() {
        if (getStatus() == NON_STARTED) return false;

        return spaces.stream()
                     .flatMap(Collection::stream)
                     .anyMatch(s -> nonNull(s.getCurrentValue()) && !s.getCurrentValue().equals(s.getExpectedValue()));
    }

    public boolean changeValue(final int col, final int row, final Integer value) {

        var space = spaces.get(col).get(row);
        if (space.isFixed()) return false;

        space.setCurrentValue(value);
        return true;
    }

    public boolean clearValue(final int col, final int row) {
        var space = spaces.get(col).get(row);

        if (space.isFixed()) {
            return false;
        }

        if (!nonNull(space.getCurrentValue())) {
            return true;
        }
        space.clearSpace();
        return true;
    }
    
    public void reset() {
        spaces.forEach(c -> c.forEach(Space::clearSpace));
    }

    public boolean gameIsFinished() {

        return (getStatus() == COMPLETED && !hasError());
    }
}
