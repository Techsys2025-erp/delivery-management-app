package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;


public class TextInputEditText extends com.google.android.material.textfield.TextInputEditText {


    public TextInputEditText(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public TextInputEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();

    }

    public TextInputEditText(Context context) {
        super(context);
        init();
    }

    private void init() {
        // TODO Auto-generated method stub
        super.setTypeface(Typeface.createFromAsset(getContext().getAssets(), FontAssetUtils.FONT_REGULAR));
    }
}