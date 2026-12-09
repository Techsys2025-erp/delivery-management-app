package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.util.AttributeSet;

import com.google.android.material.switchmaterial.SwitchMaterial;


/**
 * @author Umayaeswaran
 */

/**
 * Bold Text with custom font face 'FontAssetUtils.FONT_REGULAR'
 */

public class MSwitchBox extends SwitchMaterial {


    public MSwitchBox(Context context) {
      super(context);
		init();
    }

    public MSwitchBox(Context context, AttributeSet attrs) {
        super(context, attrs);
		init();
    }

    public MSwitchBox(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
		init();
    }

    private void init() {
		// TODO Auto-generated method stub
    	super.setTypeface(Typeface.createFromAsset(getContext().getAssets(), FontAssetUtils.FONT_BOLD));
	}

	protected void onDraw (Canvas canvas) {
        super.onDraw(canvas);
        
       
    }

}