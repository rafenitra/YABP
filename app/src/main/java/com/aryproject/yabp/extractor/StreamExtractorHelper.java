package com.aryproject.yabp.extractor;

import android.util.Log;

import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.exceptions.ParsingException;
import org.schabi.newpipe.extractor.linkhandler.LinkHandler;
import org.schabi.newpipe.extractor.stream.AudioStream;
import org.schabi.newpipe.extractor.stream.StreamExtractor;
import org.schabi.newpipe.extractor.stream.StreamInfo;

import java.io.IOException;
import java.util.List;

public class StreamExtractorHelper {
    private static  final String TAG = "StreamExtractorHelper";

    /**
     * Extrait l'URL du meilleur flux audio only pour une vidéo YouTube.
     * Retourne null si échec.
     */
    public static String getBestAUdioUrl(String youtubeUrl){
        Log.d(TAG, "Début extraction pour URL: " + youtubeUrl);
        try{
            // Récupère le service YouTube
            StreamingService service = ServiceList.YouTube;
            Log.d(TAG, "Service YouTube obtenu");

            // Crée un handler pour analyser l'URL
            LinkHandler linkHandler = service.getStreamLHFactory().fromUrl(youtubeUrl);
            Log.d(TAG, "LinkHandler créé");

            // 3. Crée le StreamExtractor à partir du service + URL (ou via le LinkHandler)
            //    C'est ça qui manquait !
            StreamExtractor extractor = service.getStreamExtractor(linkHandler);
            Log.d(TAG, "StreamExtractor créé");

            // Extrait toutes les infos de la vidéo
            StreamInfo streamInfo = StreamInfo.getInfo(extractor);
            // Récupère la liste des flux audio disponibles
            List<AudioStream> audioStreams = streamInfo.getAudioStreams();

            if(audioStreams == null || audioStreams.isEmpty()){
                Log.e(TAG, "Aucun flux audio trouvé pour " + youtubeUrl);
                return null;
            }

            // Choisit le meilleur (celui avec le bitrate le plus élevé)
            AudioStream bestStream = null;
            int maxBitrate = -1;

            for(AudioStream audioStream : audioStreams){
                Log.d(TAG, "Stream audio trouvé - bitrate: " + audioStream.getBitrate() + ", codec: " + audioStream.getCodec());
                if(audioStream.getBitrate() > maxBitrate){
                    maxBitrate = audioStream.getBitrate();
                    bestStream = audioStream;
                }
            }

            if(bestStream != null){
                String audioUrl = bestStream.getUrl();
                Log.d(TAG, "Meilleur flux audio sélectionné : bitrate=" + maxBitrate + " kbps, URL=" + audioUrl);
                return  audioUrl;
            }
        }catch (ExtractionException e) {
            Log.e(TAG, "ExtractionException: " + e.getMessage(), e);
        } catch (IOException e) {
            Log.e(TAG, "IOException (réseau ou fetch): " + e.getMessage(), e);
        } catch (Exception e) {
            Log.e(TAG, "Erreur inattendue: " + e.getMessage(), e);
        }

        Log.e(TAG, "Échec extraction - retour null");
        return null;
    }

}
