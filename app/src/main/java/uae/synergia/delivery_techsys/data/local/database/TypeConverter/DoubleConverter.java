package uae.synergia.delivery_techsys.data.local.database.TypeConverter;

import android.text.TextUtils;

import androidx.room.TypeConverter;

public class DoubleConverter {
    @TypeConverter
    public double fromTimestamp(String value) {
        return TextUtils.isEmpty(value) ? 0.0 : Double.valueOf(value);
    }

    @TypeConverter
    public String dateToTimestamp(double val) {
        return String.valueOf(val);
    }
}