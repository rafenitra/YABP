package com.aryproject.yabp.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media3.session.MediaSession;
import androidx.media3.session.MediaSessionService;

import com.aryproject.yabp.R;
import com.aryproject.yabp.player.PlayerManager;

public class PlaybackService extends MediaSessionService {

    private static final String CHANNEL_ID = "playback_channel";
    private static final int NOTIFICATION_ID = 1001;

    private MediaSession mediaSession;
    private PlayerManager playerManager;

    public static final String ACTION_PLAY = "com.aryproject.yabp.ACTION_PLAY";
    public static final String EXTRA_YOUTUBE_URL = "youtube_url";
    private static final String TAG = "PlaybackService";

    @Override
    public void onCreate() {
        super.onCreate();

        // 1. Récupérer ou créer le PlayerManager (singleton)
        playerManager = PlayerManager.getInstance(this);

        // 2. Créer la MediaSession en lui passant l'ExoPlayer
        mediaSession = new MediaSession.Builder(this, playerManager.getExoPlayer())
                .setId("PlaybackServiceSession")
                .build();

        //3. Créer le canal de notification  (obligatoire)
        createNotificationChannel();

        // 4. Démarrer le service en foreground dès le début
        startForeground(NOTIFICATION_ID, buildPlaceholderNotification());
    }

    @Nullable
    @Override
    public MediaSession onGetSession(MediaSession.ControllerInfo controllerInfo) {
        // les clients (notification, lockscreen, casque, etc.) obtiennent la session
        return mediaSession;
    }

    @Override
    public void onTaskRemoved(@Nullable Intent rootIntent) {
        // Quand l'utilisateur swipe l'app depuis les apps récentes
        // On peut choisir de continuer ou d'arrêter
        // Pour la musique → on continue généralement
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        //nettoyage propre
        if(mediaSession != null){
            mediaSession.release();
            mediaSession = null;
        }
        // On ne release PAS le player ici si on veut qu'il survive
        // (le player sera release quand on arrête vraiment la musique)
        super.onDestroy();
    }

    //  Création du canal de notification
    private void createNotificationChannel(){
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Lecture en cours",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Notification de controle de la musique");
            channel.setShowBadge(false);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if(manager!=null){
                manager.createNotificationChannel(channel);
            }
        }

    }

    //Notification placeholder (juste pour l'exemple)
    private Notification buildPlaceholderNotification(){
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(androidx.media3.session.R.drawable.media_session_service_notification_ic_music_note)
                .setContentTitle("Lecture en cours")
                .setContentText("Musique en arrière plan")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true) //importante pour le foreground
                .build();
    }

    //metheode public pour la récupération de Session
    public  MediaSession getMediaSession(){
        return mediaSession;
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();

            if (ACTION_PLAY.equals(action)) {
                String youtubeUrl = intent.getStringExtra(EXTRA_YOUTUBE_URL);
                if (youtubeUrl != null && !youtubeUrl.isEmpty()) {
                    Log.d(TAG, "Service reçu commande PLAY pour : " + youtubeUrl);

                    // On demande au PlayerManager de lancer la lecture
                    playerManager.playFromYoutubeUrl(youtubeUrl);
                }
            }
        }
        // Service sticky : il redémarre automatiquement si tué par le système
        return START_STICKY;
    }
}
