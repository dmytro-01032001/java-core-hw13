package com.example;

import java.net.http.HttpResponse;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public class Task3 {
    static String getUserTodosUrl(int id, Boolean completed) {
        if(completed == null){
            return String.format("%s/%d/todos", Task1.usersUrl, id);
        }
        return String.format("%s/%d/todos?completed=%s", Task1.usersUrl, id, completed.toString());
    }

    static JsonArray getTodos(int id, Boolean completed) throws Exception {
        String url = Task3.getUserTodosUrl(id, completed);
        HttpResponse<String> response = Task1.request(url, "GET", null);
        Gson gson = new Gson();
        return gson.fromJson(response.body(), JsonArray.class);
    }

    static void main(int userId){
        try {
            JsonArray todos = Task3.getTodos(userId, false);
            for(JsonElement todo:todos){
                System.out.println(((JsonObject)todo).get("title").getAsString());
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
