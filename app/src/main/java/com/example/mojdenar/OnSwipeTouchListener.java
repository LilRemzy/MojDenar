package com.example.mojdenar;

import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

/**
 * Razred za zaznavanje potega v levo ali desno z uporabo GestureDetector.
 * Uporablja se na zaslonu podrobnosti (DetailActivity) za preklapljanje med izdatki.
 */
public class OnSwipeTouchListener implements View.OnTouchListener {

    private final GestureDetector gestureDetector;

    public OnSwipeTouchListener(Context context) {
        gestureDetector = new GestureDetector(context, new GestureListener());
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    private final class GestureListener extends GestureDetector.SimpleOnGestureListener {

        private static final int SWIPE_THRESHOLD = 100;         // Najmanjša razdalja potega
        private static final int SWIPE_VELOCITY_THRESHOLD = 100; // Najmanjša hitrost potega

        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            if (e1 == null || e2 == null) return false;
            float diffY = e2.getY() - e1.getY();
            float diffX = e2.getX() - e1.getX();

            // Zaznaj vodoravni poteg (diffX vece od diffY)
            if (Math.abs(diffX) > Math.abs(diffY)) {
                if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        onSwipeRight(); // Poteg v desno
                    } else {
                        onSwipeLeft();  // Poteg v levo
                    }
                    return true;
                }
            }
            return false;
        }
    }

    // Metodi se preglasita v aktivnosti
    public void onSwipeRight() {}

    public void onSwipeLeft() {}
}