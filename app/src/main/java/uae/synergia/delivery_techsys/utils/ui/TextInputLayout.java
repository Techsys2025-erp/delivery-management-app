package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;


public class TextInputLayout extends com.google.android.material.textfield.TextInputLayout {


    public TextInputLayout(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public TextInputLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();

    }

    public TextInputLayout(Context context) {
        super(context);
        init();
    }

    private void init() {
        // TODO Auto-generated method stub
        super.setTypeface(Typeface.createFromAsset(getContext().getAssets(), FontAssetUtils.FONT_REGULAR));
    }
}