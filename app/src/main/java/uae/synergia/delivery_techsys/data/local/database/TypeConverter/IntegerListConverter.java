package uae.synergia.delivery_techsys.data.local.database.TypeConverter;

import android.text.TextUtils;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class IntegerListConverter {

    @TypeConverter
    public String fromIntegerList(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
//        StringBuilder stringBuilder = new StringBuilder();
//        stringBuilder.append("" + values.get(0));
//        for (int i = 1; i < values.size(); i++) {
//            stringBuilder.append(",");
//            stringBuilder.append("" + values.get(i));
//        }
//        return stringBuilder.toString();
        Gson gson = new Gson();
        Type typeToken = new TypeToken<List<Integer>>() {}.getType();
        String s = gson.toJson(values, typeToken);
        return s;
    }

    @TypeConverter
    public List<Integer> toIntegerList(String value) {
        if (TextUtils.isEmpty(value)) {
            return null;
        }
//        List<Integer> list = new ArrayList<>();
//        try {
//            if (value.contains(",")) {
//                String[] val = value.split(",");
//                for (String s : val) {
//                    list.add(Integer.valueOf(s));
//                }
//            } else
//                list.add(Integer.valueOf(value));
//        } catch (NumberFormatException e) {
//            e.printStackTrace();
//        }
//        return list;
        Gson gson = new Gson();
        Type typeToken = new TypeToken<List<Integer>>() {}.getType();
        List<Integer> list = gson.fromJson(value, typeToken);
        return list;
    }

}