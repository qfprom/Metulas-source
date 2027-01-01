package o;

import android.webkit.WebView;

/**
 * Finds the picture under the pointer in a web page. Suggested name: FindImageAt. a=page, b=callback, c=x, d=y.
 */
public final class Y implements Runnable {
    public final c0 a;
    public final G3 b;
    public final float c;
    public final float d;

    // Stores the captured values.
    public Y(c0 page, G3 callback, float x, float y) {
        this.a = page;
        this.b = callback;
        this.c = x;
        this.d = y;
    }

    // Asks the hit test first, then a script; the callback gets the picture URL or null. Suggested name: run.
    public final void run() {
        G3 callback = this.b;
        c0 page = this.a;
        String hitUrl = null;
        if (page != null) {
            WebView webView = page.a;
            if (webView != null) {
                try {
                    WebView.HitTestResult hit = webView.getHitTestResult();
                    if (hit != null && (hit.getType() == 5 || hit.getType() == 8)) {
                        hitUrl = hit.getExtra();
                    }
                } catch (Throwable ignored) {
                }
                float density = Math.max(0.5f, page.a.getResources().getDisplayMetrics().density);
                page.a.evaluateJavascript("(function(){var x=" + this.c / density + ",y=" + this.d / density + ";var els=document.elementsFromPoint?document.elementsFromPoint(x,y):[document.elementFromPoint(x,y)];for(var i=0;i<els.length;i++){var el=els[i];if(!el)continue;if(el.tagName===\'IMG\'&&(el.currentSrc||el.src))return el.currentSrc||el.src;var img=el.querySelector?el.querySelector(\'img\'):null;if(img&&(img.currentSrc||img.src)){var r=img.getBoundingClientRect();if(x>=r.left-8&&x<=r.right+8&&y>=r.top-8&&y<=r.bottom+8)return img.currentSrc||img.src;}try{var bg=getComputedStyle(el).backgroundImage;if(bg&&bg!==\'none\'){var m=bg.match(/url\\([\"\']?([^\"\')]+)[\"\']?\\)/);if(m&&m[1])return m[1];}}catch(e){}}return \'\';})()", new M(callback, hitUrl));
                return;
            }
        }
        callback.accept(null);
    }
}
