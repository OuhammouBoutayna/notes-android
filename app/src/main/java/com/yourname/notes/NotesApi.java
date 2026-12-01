package com.yourname.notes;

import java.util.List;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface NotesApi {
    @GET("notes")
    Call<List<Note>> getNotes();

    @POST("notes")//le path
    Call<Note> createNote(@Body NotesInput input);

    @PUT("notes/{id}")
    Call<Note> updateNote(@Path("id") int id, @Body NotesInput input);

    @DELETE("notes/{id}")
    Call<Void> deleteNote(@Path("id") int id);
}
