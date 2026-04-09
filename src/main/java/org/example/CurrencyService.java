package org.example;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;

public class CurrencyService {
    private final OkHttpClient client = new OkHttpClient();
    private static final String BASE_URL = "https://open.er-api.com/v6/latest/";

    public String getRates(String baseCurrency){
        Request request = new Request.Builder().url(BASE_URL + baseCurrency).build();
        try (Response response = client.newCall(request).execute()){
            String body = response.body().string();
            JsonObject jsonObject = JsonParser.parseString(body).getAsJsonObject();
            JsonObject rates = jsonObject.getAsJsonObject("rates");
            double azn = rates.get("AZN").getAsDouble();
            double eur = rates.get("EUR").getAsDouble();
            double usd = rates.get("USD").getAsDouble();
            return "Valyuta mezenneleri: \n" +
                    "AZN: " +azn +"\n" +
                    "EUR: "+ eur +"\n" +
                    "USD: " +usd;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private double getRate(String from,String to){
        Request request = new Request.Builder().url(BASE_URL + from).build();
        try (Response response = client.newCall(request).execute()){
            String body = response.body().string();
            JsonObject jsonObject = JsonParser.parseString(body).getAsJsonObject();
            JsonObject rates = jsonObject.getAsJsonObject("rates");
            return rates.get(to.toUpperCase()).getAsDouble();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String convertAmount(String from, String to, double amount){
        double rate = getRate(from, to);
        return String.format("%.2f %s = %.2f %s", amount, from, amount * rate, to);
    }
}