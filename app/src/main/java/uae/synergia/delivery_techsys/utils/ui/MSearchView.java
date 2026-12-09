package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.appcompat.widget.SearchView;

import uae.synergia.delivery_techsys.R;


public class MSearchView extends SearchView {


    public MSearchView(Context context) {
        super(context);
        init();
    }

    public MSearchView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MSearchView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        // TODO Auto-generated method stub
        TextView v = findViewById(R.id.search_src_text);
        if (v != null)
            v.setTypeface(Typeface.createFromAsset(getContext().getAssets(), FontAssetUtils.FONT_REGULAR));
    }

    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);


    }

}