package uae.synergia.delivery_techsys.utils;

public enum StepDown {
    DISPATCH(1), LOAD_SMALL_DATA(2),PRICE_LIST(2), CATALOGUE(3), CUSTOMER(4), INVOICE(5), INVOICE_OUT_STANDING(6);

    private final int value;

    private StepDown(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
