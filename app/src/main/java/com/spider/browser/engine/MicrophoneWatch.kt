package com.spider.browser.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface

/** Tells [MicrophoneService] while a page records, so a call goes on when the browser is put away. */
internal class MicrophoneWatch(private val context: Context) {
    /** Set once the person let this page use the microphone; until then nothing a page says counts. */
    @Volatile var allowed = false

    @JavascriptInterface
    fun set(on: Boolean) {
        if (allowed) main.post { MicrophoneService.update(context, this, on && allowed) }
    }

    /** Another page is loading or this one is closed. */
    fun stop() {
        if (!allowed) return
        allowed = false
        MicrophoneService.update(context, this, false)
    }

    companion object {
        const val NAME = "SpiderMicrophone"
        private val main = Handler(Looper.getMainLooper())

        /** Counts the sound tracks a page records. A track ends by its stop() or by itself. */
        const val SCRIPT = """(function(){try{
var bridge=window.$NAME,md=navigator.mediaDevices;if(!bridge||!md||!md.getUserMedia||md.__spiderWatched)return;
Object.defineProperty(md,'__spiderWatched',{value:true});
var live=new Set(),get=md.getUserMedia.bind(md);
function done(t){if(live.delete(t)&&!live.size)bridge.set(false);}
function watch(t){if(t.kind!=='audio')return;live.add(t);bridge.set(true);t.addEventListener('ended',function(){done(t);});
var stop=t.stop.bind(t);t.stop=function(){stop();done(t);};}
md.getUserMedia=function(c){return get(c).then(function(s){try{s.getAudioTracks().forEach(watch);}catch(e){}return s;});};
}catch(e){}})();"""
    }
}
