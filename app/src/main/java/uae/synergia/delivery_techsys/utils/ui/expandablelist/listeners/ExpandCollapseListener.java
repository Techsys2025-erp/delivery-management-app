package uae.synergia.delivery_techsys.utils.ui.expandablelist.listeners;

public interface ExpandCollapseListener {


    void onGroupExpanded(int positionStart, int itemCount);

    void onGroupCollapsed(int positionStart, int itemCount);
}
