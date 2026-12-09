package uae.synergia.delivery_techsys.utils.ui.expandablelist.listeners;


import uae.synergia.delivery_techsys.utils.ui.expandablelist.models.ExpandableGroup;

public interface GroupExpandCollapseListener {

    void onGroupExpanded(ExpandableGroup group);

    void onGroupCollapsed(ExpandableGroup group);
}
