package uae.synergia.delivery_techsys.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Embedded;

import java.util.Objects;

public class DeliveryDetail implements Parcelable {

    private String invoice_number;

    public DeliveryDetail() {
    }

    protected DeliveryDetail(Parcel in) {
        invoice_number = in.readString();
    }

    public static final Creator<DeliveryDetail> CREATOR = new Creator<DeliveryDetail>() {
        @Override
        public DeliveryDetail createFromParcel(Parcel in) {
            return new DeliveryDetail(in);
        }

        @Override
        public DeliveryDetail[] newArray(int size) {
            return new DeliveryDetail[size];
        }
    };

    public String getInvoice_number() {
        return invoice_number;
    }

    public void setInvoice_number(String invoice_number) {
        this.invoice_number = invoice_number;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(invoice_number);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeliveryDetail that = (DeliveryDetail) o;
        return Objects.equals(invoice_number, that.invoice_number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(invoice_number);
    }
}
