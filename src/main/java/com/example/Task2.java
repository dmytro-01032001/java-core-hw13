package com.example;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.net.http.HttpResponse;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class Task2 {
    static String getUserPostsUrl(int id) {
        return String.format("%s/%d/posts", Task1.usersUrl, id);
    }

    static String getPostComments(int id) {
        return String.format("https://jsonplaceholder.typicode.com/posts/%d/comments", id);
    }

    static JsonArray getPosts(int id) throws Exception {
        String url = Task2.getUserPostsUrl(id);
        HttpResponse<String> response = Task1.request(url, "GET", null);
        Gson gson = new Gson();
        return gson.fromJson(response.body(), JsonArray.class);
    }

    static JsonObject getLastPost(int userId) throws Exception{
        JsonArray posts = Task2.getPosts(userId);
        return (JsonObject)posts.get(posts.size() - 1);
    }
    
    static JsonArray getLastPostComments(int postId) throws Exception{
        String url = Task2.getPostComments(postId);
        HttpResponse<String> response = Task1.request(url, "GET", null);
        Gson gson = new Gson();
        return gson.fromJson(response.body(), JsonArray.class);
    }

    static void main(int userId) {
        JsonObject lastPost;
        try {
            lastPost = Task2.getLastPost(userId);
            int postId = lastPost.get("id").getAsInt();
            String fileName = String.format("user-%d-post-%d-comments.json", userId, postId);
            JsonArray comments = Task2.getLastPostComments(postId);
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
                writer.write(gson.toJson(comments));
                System.out.println("Comments written to " + fileName);
            } catch (IOException e) {
                System.err.println("Error: " + e.getMessage());
            }
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }



    }
}
