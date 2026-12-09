package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.util.AttributeSet;

import com.google.android.material.button.MaterialButton;

public class RegularButton extends MaterialButton {

    public RegularButton(Context context) {
        super(context);
    }

    public RegularButton(Context context, AttributeSet attrs) {
        super(context, attrs);
        CustomFontHelper.setCustomFont(this, context, attrs);
    }

    public RegularButton(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        CustomFontHelper.setCustomFont(this, context, attrs);
    }
}