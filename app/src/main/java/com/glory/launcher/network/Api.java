package com.glory.launcher.network;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.http.GET;

public interface Api {

    @GET("prime/api.json")
    Call<Links> getLinks();

    @GET("prime/servers.json")
    Call<ArrayList<Server>> getServers();

    @GET("prime/news.json")
    Call<ArrayList<Story>> getStories();
}
