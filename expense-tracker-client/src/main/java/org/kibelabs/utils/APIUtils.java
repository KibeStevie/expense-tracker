package org.kibelabs.utils;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

import com.google.gson.JsonObject;

public class APIUtils {
    private static final String BASE_URL = "http://localhost:8080/api/v1";
    public enum RequestMethod {
        GET, POST, PUT, DELETE
    }

    public static HttpURLConnection fetchApi(String endpoint, RequestMethod method, JsonObject jsonData) throws IOException {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method.name());

        if (jsonData != null && method != RequestMethod.GET) {
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("accept", "application/json");
            connection.setDoOutput(true);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonData.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
        }

        return connection;
    }

    public static String readApiResponse(HttpURLConnection conn){
        try{
            StringBuilder resultJson =  new StringBuilder();

            Scanner scanner = new Scanner(conn.getInputStream());

            // loop through each line in the response and append it to the stringbuilder
            while(scanner.hasNext()){
                resultJson.append(scanner.nextLine());
            }

            scanner.close();

            return resultJson.toString();
        }catch (IOException e){
            e.printStackTrace();
        }

        return null;
    }
}
