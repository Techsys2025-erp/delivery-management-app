package uae.synergia.delivery_techsys.interfaces;

import android.location.Location;

public interface LocationListener {
    void locationFound(Location location);

    void error(String err);
}
