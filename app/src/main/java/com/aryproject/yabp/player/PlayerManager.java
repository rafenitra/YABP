package com.aryproject.yabp.player;

import android.content.Context;
import android.os.Handler;
import android.util.Log;

import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.okhttp.OkHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;

import com.aryproject.yabp.extractor.DownloadImpl;
import com.aryproject.yabp.extractor.StreamExtractorHelper;

@UnstableApi
public class PlayerManager implements Player.Listener {
    private static final String TAG = "PlayerManager";
    private ExoPlayer exoPlayer;
    private Context applicationContext;

    private static PlayerManager instance;

    private String currentVideoUrl;
    private String currentAudioUrl;


    private PlayerManager(Context context){
        this.applicationContext = context.getApplicationContext();

        // Configuration basique ExoPlayer pour audio-only
        exoPlayer = new ExoPlayer.Builder(applicationContext)
                .setAudioAttributes(
                        new AudioAttributes.Builder()
                                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                                .setUsage(C.USAGE_MEDIA)
                                .build(),
                        true                     // handleAudioFocus = true
                )
                .setHandleAudioBecomingNoisy(true)   // pause automatique si casque débranché
                .build();

        exoPlayer.addListener(this);
    }

    public static synchronized PlayerManager getInstance(Context context){
        if(instance == null ){
            instance = new PlayerManager(context);
        }
        return instance;
    }


    public void playFromYoutubeUrl(String youtubeUrl){
        this.currentVideoUrl = youtubeUrl;
        extractAndPlay(youtubeUrl);
    }


    private void extractAndPlay(String youtubeUrl){
        new Thread(() -> {
            String audioUrl = StreamExtractorHelper.getBestAUdioUrl(youtubeUrl);
            if(audioUrl != null ){
                currentAudioUrl = audioUrl;
                Log.d(TAG, "Nouvelle URL audio extraite, lecture en cours...");

                // On doit repasser sur le thread principal pour ExoPlayer
                Handler mainHandler = new Handler(applicationContext.getMainLooper());
                mainHandler.post(()->{
                   MediaItem mediaItem = MediaItem.fromUri(audioUrl);
                   exoPlayer.setMediaItem( mediaItem);
                   exoPlayer.prepare();
                   exoPlayer.setPlayWhenReady(true);
                });
            } else {
                Log.e(TAG, "Impossible d'extraire l'URL audio");
            }
        }).start();
    }

    /**
     * Joue une URL audio (appelée depuis le helper d'extraction)
     */
    public void playAudioUrl(String audioUrl){
        if(audioUrl == null || audioUrl.isEmpty()){
            Log.e(TAG,"URL audio invalide");
            return;
        }

        Log.d(TAG, "Lecture de : "+ audioUrl);

        // ✅ DataSource avec headers YouTube + timeout augmenté

        OkHttpDataSource.Factory dataSourceFactory = new OkHttpDataSource.Factory(
                DownloadImpl.getInstance().getClient()
        )
                .setUserAgent("com.google.android.youtube/19.09.37 (Linux; U; Android 11) gzip")
                .setDefaultRequestProperties(new java.util.HashMap<String, String>() {{
                    put("Origin", "https://www.youtube.com");
                    put("Referer", "https://www.youtube.com/");
                }});

        ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(audioUrl));

        exoPlayer.setMediaSource(mediaSource);
        exoPlayer.prepare();
        exoPlayer.setPlayWhenReady(true); //lance auto quand prêt
    }

    public void pause(){
        exoPlayer.setPlayWhenReady(false);
    }

    public void resume() {
        exoPlayer.setPlayWhenReady(true);
    }

    public void stopAndRelease(){
        if(exoPlayer != null){
            exoPlayer.stop();
            exoPlayer.release();
            exoPlayer = null;
        }
        instance = null;
    }

    public ExoPlayer getExoPlayer(){
        return exoPlayer;
    }

    //Listener
    @Override
    public void onPlaybackStateChanged(int playbackState) {
        switch (playbackState){
            case Player.STATE_BUFFERING:
                Log.d(TAG, "Buffering...");
                break;
            case Player.STATE_READY:
                Log.d(TAG, "Prêt à jouer - durée: " + exoPlayer.getDuration()/1000);
                break;
            case Player.STATE_ENDED:
                Log.d(TAG, "Lecture terminée");
                break;
            case Player.STATE_IDLE:
                Log.d(TAG, "Idle");
                break;
        }
    }

    @Override
    public void onPlayerError(PlaybackException error) {
        Log.e(TAG, "Erreur playback détaillée", error);
        Log.e(TAG, "Error code: " + error.errorCode);
        Log.e(TAG, "Error message: " + error.getMessage());
        if (error.getCause() != null) {
            Log.e(TAG, "Cause: " + error.getCause().getMessage(), error.getCause());
        }

        Log.e(TAG, "Position actuelle : " + exoPlayer.getCurrentPosition()/1000 + " secondes");

        if (currentVideoUrl != null) {
            Log.d(TAG, "Tentative de récupération d'une nouvelle URL audio...");
            extractAndPlay(currentVideoUrl);
        }
    }
}
