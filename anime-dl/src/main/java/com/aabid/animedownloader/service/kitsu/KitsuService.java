package com.aabid.animedownloader.service.kitsu;

import com.aabid.animedownloader.service.anilist.AnilistID;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

public class KitsuService {

    private static final HttpUrl BASE_API_URL = new HttpUrl.Builder()
            .scheme("https")
            .host("kitsu.io")
            .addPathSegment("api")
            .addPathSegment("edge")
            .build();

    private static final Logger log = LoggerFactory.getLogger(KitsuService.class);

    @NonNull
    private OkHttpClient client;

    @NonNull
    private ObjectMapper mapper;

    public KitsuService(@NonNull OkHttpClient client, @NonNull ObjectMapper mapper) {
        this.client = client;
        this.mapper = mapper;
    }

    @NonNull
    public KitsuID toKitsuID(@NonNull AnilistID anilistID) throws IOException {
        HttpUrl mapUrl = BASE_API_URL.newBuilder()
                .addPathSegment("mappings")
                .addQueryParameter("filter[externalSite]", "anilist/anime")
                .addQueryParameter("filter[externalId]", anilistID.toString())
                .addQueryParameter("include", "item")
                .build();

        Request request = new Request.Builder()
                .url(mapUrl)
                .build();

        log.debug("Making request to {}", mapUrl);

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404) {
                    throw new KitsuNotFoundException("KitsuID do not exist for AnilistID: " + anilistID);
                }

                throw new KitsuException("Kitsu API return unexpected code: " + response.code());
            }

            String json = response.body().string();
            int id = mapper.readTree(json)
                    .required("data")
                    .asArray()
                    .get(0)
                    .required("relationships")
                    .required("item")
                    .required("data")
                    .required("id")
                    .asInt();
            return KitsuID.of(id);
        } catch (KitsuException e) {
            throw e;
        } catch (IOException e) {
            throw new KitsuException("Unable to get kitsu id from anilist", e);
        }
    }

    @NonNull
    public KitsuEpisode queryEpisode(@NonNull KitsuID kitsuID, int episode) throws IOException {
        HttpUrl mapUrl = BASE_API_URL.newBuilder()
                .addPathSegment("anime")
                .addPathSegment(kitsuID.toString())
                .addPathSegment("episodes")
                .addQueryParameter("filter[number]", String.valueOf(episode))
                .build();

        Request request = new Request.Builder()
                .url(mapUrl)
                .build();

        log.debug("Making request to {}", mapUrl);

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404) {
                    throw new KitsuNotFoundException("Episode do not exist for KitsuID: " + kitsuID);
                }

                throw new KitsuException("Kitsu API return unexpected code: " + response.code());
            }

            String json = response.body().string();
            JsonNode attribute = mapper.readTree(json)
                    .required("data")
                    .asArray()
                    .get(0)
                    .required("attributes");

            EpisodeResponse eps = mapper.convertValue(attribute, EpisodeResponse.class);
            return new KitsuEpisode(
                    kitsuID, episode, eps.canonicalTitle
            );
        } catch (KitsuException e) {
            throw e;
        } catch (IOException e) {
            throw new KitsuException("Unable to get kitsu id from anilist", e);
        }
    }

}
