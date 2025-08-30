package ao.com.game.model;

public enum GameStatusEnum {

    NON_STARTED("Non initialized"),
    INCOMPLETE("Incomplete"),
    COMPLETED("Completed");

    private String label;

    GameStatusEnum(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

}
