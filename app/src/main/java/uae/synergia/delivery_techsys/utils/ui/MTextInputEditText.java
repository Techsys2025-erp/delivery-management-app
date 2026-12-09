package uae.synergia.delivery_techsys.utils.ui;

import uae.synergia.delivery_techsys.utils.log.MLog;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.util.AttributeSet;

import com.google.android.material.textfield.TextInputEditText;

import uae.synergia.delivery_techsys.R;


public class MTextInputEditText extends TextInputEditText {


    public MTextInputEditText(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(attrs);
    }

    public MTextInputEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);

    }

    public MTextInputEditText(Context context) {
        super(context);
        init(null);
    }

    private void init(AttributeSet attrs) {
        if (attrs != null) {
            TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.CustomView);
            String fontName = a.getString(R.styleable.CustomView_mFont);
            try {
                if (fontName != null) {
                    Typeface myTypeface = Typeface.createFromAsset(getContext().getAssets(), "fonts/" + fontName);
                    setTypeface(myTypeface);
                }
            } catch (Exception e) {
                MLog.trace(e);
            }
            a.recycle();
        }
    }
}