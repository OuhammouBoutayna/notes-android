package com.yourname.notes;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface API  {
    @POST("login")
    Call<String> login(@Body Logindata logindata );
}