package uae.synergia.delivery_techsys.interfaces;

public enum ConsigneeStatus {
    COLLECTED(1),REACHED(2),CANCEL(3),PAUSE(4),STOP(5),DONE(6),END_JOURNEY(7);
    private int value;

    ConsigneeStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
