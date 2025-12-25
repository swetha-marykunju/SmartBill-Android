package com.example.expensetracker;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface CurrencyService {
    @GET("latest")
    Call<CurrencyResponse> getLatestRates(@Query("from") String base);
}