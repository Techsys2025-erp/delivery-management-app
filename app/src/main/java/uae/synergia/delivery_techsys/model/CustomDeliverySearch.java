package uae.synergia.delivery_techsys.model;

import androidx.annotation.Nullable;
import androidx.core.util.Pair;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;

public class CustomDeliverySearch extends MediatorLiveData<Pair<String, String>> {
    public CustomDeliverySearch(LiveData<String> search, LiveData<String> status) {
        addSource(search, new Observer<String>() {
            public void onChanged(@Nullable String first) {
                setValue(Pair.create(first, status.getValue()));
            }
        });
        addSource(status, new Observer<String>() {
            public void onChanged(@Nullable String second) {
                setValue(Pair.create(search.getValue(), second));
            }
        });
    }
}
