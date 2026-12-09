package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;

public class RegularEditText extends androidx.appcompat.widget.AppCompatEditText {

    public RegularEditText(Context context) {
        super(context);
        init(context);
    }

    public RegularEditText(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public RegularEditText(Context context, AttributeSet attrs, int defStyle) {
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