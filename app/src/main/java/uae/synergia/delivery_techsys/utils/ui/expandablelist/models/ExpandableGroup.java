package uae.synergia.delivery_techsys.utils.ui.expandablelist.models;

import android.os.Parcelable;

import java.util.List;

public abstract class ExpandableGroup<T extends Parcelable>  {
  public abstract String getTitle();

  public abstract List<T> getItems();

  public int getItemCount() {
    return getItems() == null ? 0 : getItems().size();
  }

  @Override
  public String toString() {
    return "ExpandableGroup{" +
        "title='" + getTitle() + '\'' +
        ", items=" + getItems() +
        '}';
  }

}
