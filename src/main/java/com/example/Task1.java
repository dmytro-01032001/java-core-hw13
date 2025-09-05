package com.example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublisher;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.List;

import java.lang.reflect.Type;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import lombok.Data;


@Data
class User {
    int id;
    String name;
    String username;
    String email;
    String phone;
}


public class Task1 {
    static String usersUrl = "https://jsonplaceholder.typicode.com/users";
    static String userJsonString = "{\n" + //
                "  \"name\": \"John Doe\",\n" + //
                "  \"username\": \"johndoe92\",\n" + //
                "  \"email\": \"john.doe@example.com\",\n" + //
                "  \"address\": {\n" + //
                "    \"street\": \"Elm Street\",\n" + //
                "    \"suite\": \"Apt. 101\",\n" + //
                "    \"city\": \"Springfield\",\n" + //
                "    \"zipcode\": \"62704-2002\",\n" + //
                "    \"geo\": {\n" + //
                "      \"lat\": \"39.7817\",\n" + //
                "      \"lng\": \"-89.6501\"\n" + //
                "    }\n" + //
                "  },\n" + //
                "  \"phone\": \"1-800-555-1234 x98765\",\n" + //
                "  \"website\": \"johndoe.com\",\n" + //
                "  \"company\": {\n" + //
                "    \"name\": \"Doe Industries\",\n" + //
                "    \"catchPhrase\": \"Innovating for the future\",\n" + //
                "    \"bs\": \"empowering seamless digital transformations\"\n" + //
                "  }\n" + //
                "}";
    
    static HttpResponse<String> request(String url, String method, BodyPublisher body) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json");
        if(method == "GET"){
            builder.GET();
        } else if(method == "DELETE"){
            builder.DELETE();
        } else {
            builder.method(method, body);
        };
            HttpRequest request = builder.build();

            HttpResponse<String> response =
            client.send(request, BodyHandlers.ofString());
            return response;
    }

    private static String getUserIdUrl(int id){
        return String.format("%s/%d", usersUrl, id);
    }

    static List<User> get() throws Exception {
        HttpResponse<String> response = Task1.request(usersUrl, "GET", null);
        Gson gson = new Gson();
        JsonArray users = gson.fromJson(response.body(), JsonArray.class);
        Type userListType = new TypeToken<List<User>>() {}.getType();
        List<User> usersList = gson.fromJson(users, userListType);
        return usersList;
    }

    public static void post() {
        BodyPublisher body = BodyPublishers.ofString(userJsonString);
        
        HttpResponse<String> response;
        try {
            response = Task1.request(usersUrl, "POST", body);
            System.out.println("response code: " + response.statusCode());
            Gson gson = new Gson();
            JsonObject user = gson.fromJson(response.body(), JsonObject.class);
            System.out.println("new user id: " + user.get("id"));
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }        

    }

    static void put(int id) {
        String userIdUrl = Task1.getUserIdUrl(id);
        String newName = String.format("{\"id\": %d,\"name\":\"John2 Doe2\"}", id);
        BodyPublisher body = BodyPublishers.ofString(newName);
        try {
            HttpResponse<String> response = Task1.request(userIdUrl, "PUT", body);
            System.out.println(response.statusCode());
            System.out.println(response.body());
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    static void delete(int id) {
        String userIdUrl = Task1.getUserIdUrl(id);
        try {
            HttpResponse<String> response = Task1.request(userIdUrl, "DELETE", null);
            System.out.println("DELETE got response code " + response.statusCode());
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    static void getUser(int id) {
        try {
            HttpResponse<String> response = Task1.request(Task1.getUserIdUrl(id), "GET", null);
            Gson gson = new Gson();
            JsonObject user = gson.fromJson(response.body(), JsonObject.class);
            System.out.println("Got user with id=" + user.get("id"));
            System.out.println(" and name: " + user.get("name"));
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    static void getUser(String username) {
        String userNameUrl = String.format("%s?username=%s", usersUrl, username);
        try {
            HttpResponse<String> response = Task1.request(userNameUrl, "GET", null);
            Gson gson = new Gson();
            JsonArray users = gson.fromJson(response.body(), JsonArray.class);
            Type userListType = new TypeToken<List<User>>() {}.getType();
            List<User> usersList = gson.fromJson(users, userListType);
            // System.out.println(usersList.size());
            // System.out.println(usersList.get(0).id);
            System.out.println("Got user with username=" + usersList.get(0).username);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    static void main() {
        try {
            List<User> users = Task1.get();
            System.out.println("Last user id: " + users.get(users.size() - 1).id);
            Task1.post();
            System.out.println("\nUpdating user with id=10");
            Task1.put(users.size());  // id=10, the old user, not we created

            System.out.println("\nGetting all users and printing name of the last one");
            users = Task1.get();
            System.out.println(users.get(users.size() - 1).name);

            System.out.println("\nDeleting user with id=10");
            Task1.delete(10);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        System.out.println("\nFetching user with id=9");
        Task1.getUser(9);
        System.out.println("\nFetching user with username=Moriah.Stanton");
        Task1.getUser("Moriah.Stanton");
    }
}
