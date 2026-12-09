package uae.synergia.delivery_techsys.data.local.database.TypeConverter;

import androidx.room.TypeConverter;

public class BooleanConverter {
    @TypeConverter
    public boolean fromIntegerTo(int value) {
        return value == 0 ? false : true;
    }

    @TypeConverter
    public int fromBooleanTo(boolean val) {
        if (val) {
            return 1;
        } else {
            return 0;
        }
    }
}