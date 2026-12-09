package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatAutoCompleteTextView;

public class RegularAutoCompleteTextView extends AppCompatAutoCompleteTextView {

    public RegularAutoCompleteTextView(Context context) {
        super(context);
        init(context);
    }

    public RegularAutoCompleteTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public RegularAutoCompleteTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(context);
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    public void init(Context context) {
        try {
            Typeface myFont = Typeface.createFromAsset(context.getAssets(), "fonts/Roboto_Regular.ttf");

            setTypeface(myFont);
        } catch (Exception e) {
        }
    }
}