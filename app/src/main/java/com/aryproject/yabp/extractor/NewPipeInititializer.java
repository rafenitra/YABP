package com.aryproject.yabp.extractor;

import android.content.Context;
import android.util.Log;

import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.downloader.Downloader;

public class NewPipeInititializer {

    private static boolean initialized = false;

    public static synchronized  void init(Context context){
        if(initialized){
            return;
        }

        try{
            Downloader downloader = DownloadImpl.getInstance();

            NewPipe.init(downloader);

            initialized = true;
            Log.d("NewPipeInit", "NewPipeInit initialisé correctement avec DownloadImpl");
        } catch (Exception e) {
            Log.e("NewPipeInit", "Echec initialisation NewPipeInit ");
        }
    }
}
