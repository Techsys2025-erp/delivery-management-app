package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.cardview.widget.CardView;


/**
 * @author Umayaeswaran
 */

/**
 * Bold Text with custom font face 'FontAssetUtils.FONT_REGULAR'
 */

public class RoundedCardView extends CardView {
    private float radius = 18.0f;
    private Path path;
    private RectF rect;

    public RoundedCardView(Context context) {
      super(context);
      init();

    }

    public RoundedCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();

    }

    public RoundedCardView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();

    }
    private void init() {
        path = new Path();

    }
	protected void onDraw (Canvas canvas) {
        rect = new RectF(0, 0, this.getWidth(), this.getHeight());
        path.addRoundRect(rect, radius, radius, Path.Direction.CW);
        canvas.clipPath(path);
        super.onDraw(canvas);
       
    }

}