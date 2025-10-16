import com.google.gson.Gson;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import model.Task;
import service.TaskManager;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;


public class HttpMyServer {
    static TaskManager tm =  new TaskManager();
    static Gson gson = new Gson();

    public static void sendResponse(HttpExchange hex,Integer code,String body) throws IOException {
        byte[] bytesToSend = body.getBytes(StandardCharsets.UTF_8);
        hex.getResponseHeaders().set("Content-Type", "Application/JSON");
        hex.sendResponseHeaders(code,bytesToSend.length);
        OutputStream os = hex.getResponseBody();
        os.write(bytesToSend);
        os.close();
    }

    public static void getHandler(HttpExchange hex)  throws IOException {
        String query = hex.getRequestURI().getQuery();
        //отсылаю запросы http://localhost:8080/tasks?1 - получить задачу по Id; http://localhost:8080/tasks - получить все задачи
        if (query != null){
            try {
                Integer id = Integer.parseInt(query);
                Task t = tm.getTask(id);
                String json = gson.toJson(t);
                sendResponse(hex,200,json);
            } catch (Exception e){
                sendResponse(hex,404,"Not Found");
            }
        } else {
            try {
                String json = gson.toJson(tm.getTaskList());
                sendResponse(hex, 200, json);
            } catch (Exception e){
                sendResponse(hex,404,"Not Found");
            }
        }
    }

    public static void postHandler(HttpExchange hex) throws IOException {
        // отсылаю body вида {"taskName" : "someName"}
        String body = new String(hex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            Integer newId = tm.addTask(gson.fromJson(body, Task.class).getTaskName());
            String json = gson.toJson(tm.getTask(newId));
            sendResponse(hex, 200, json);
        } catch (Exception e)  {
            sendResponse(hex,400,"Wrong request");
        }
    }

    public static void putHandler(HttpExchange hex) throws IOException {
        // отсылаю body вида {"taskId": oldId ,"taskName" : "newName"}
        String body = new String(hex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        try {
            Task t = tm.updateTask(gson.fromJson(body,Task.class));
            String json = gson.toJson(t);
            sendResponse(hex,200,json);
        } catch (Exception e)  {
            sendResponse(hex, 400, "Wrong request");
        }
    }

    public static void deleteHandler(HttpExchange hex) throws IOException {
        // отсылаю query вида http://localhost:8080/tasks?1
        String query = hex.getRequestURI().getQuery();
        try {
            Integer id = Integer.parseInt(query);
            tm.removeTask(id);
            String json = "{\"status\":\"deleted_id\":" + id + "}";
            sendResponse(hex,200,json);
        } catch (Exception e)  {
            sendResponse(hex,404,"Not Found");
        }
    }


    public static void main(String[] args) throws IOException {
        HttpServer myServer = HttpServer.create(new InetSocketAddress(8080), 0);
        tm.addTask("MyTask1");
        tm.addTask("MyTask2");

        myServer.createContext("/tasks",exchange -> {
            try {
                switch (exchange.getRequestMethod()) {
                    case "GET" ->{getHandler(exchange);}
                    case "POST" -> {postHandler(exchange);}
                    case "PUT" -> {putHandler(exchange);}
                    case "DELETE" -> {deleteHandler(exchange);}
                }
            } catch (Exception e) {
                sendResponse(exchange,500,"{\"error\":\""+e.getMessage()+"\"}");
            }

        });

        myServer.start();

    }
}
