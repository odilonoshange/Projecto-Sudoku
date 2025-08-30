package ao.com.game.model;

public class Space {
    private Integer currentValue;
    private final int expectedValue;
    private final boolean fixed;

    public Space(final int expectedValue, final boolean fixed) {
        this.expectedValue = expectedValue;
        this.fixed = fixed;
        if (fixed) currentValue = expectedValue;
    }

    public Integer getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(Integer currentValue) {
        if (isFixed()) return;
        this.currentValue = currentValue;
    }

    public int getExpectedValue() {
        return expectedValue;
    }

    public boolean isFixed() {
        return fixed;
    }

    public void clearSpace() {
        this.currentValue = null;
    }
    
}
