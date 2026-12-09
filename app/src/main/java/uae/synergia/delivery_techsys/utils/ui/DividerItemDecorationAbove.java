package uae.synergia.delivery_techsys.utils.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import uae.synergia.delivery_techsys.R;

public class DividerItemDecorationAbove extends RecyclerView.ItemDecoration {
    private final int dividerHeight;
    private final Paint dividerPaint;

    public DividerItemDecorationAbove(Context context, int orientation) {
        dividerHeight = context.getResources().getDimensionPixelSize(R.dimen.divider_height);
        dividerPaint = new Paint();
        dividerPaint.setColor(context.getResources().getColor(R.color.gery_inactive));
    }

    @Override
    public void onDrawOver(@NonNull Canvas canvas, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        int childCount = parent.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = parent.getChildAt(i);
            int top = child.getTop();
            int bottom = top + dividerHeight;
            canvas.drawRect(child.getLeft(), top, child.getRight(), bottom, dividerPaint);
        }
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        outRect.set(0, dividerHeight, 0, 0);
    }
}