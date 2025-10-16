import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

public class HttpMyClient {

    static URI uriBase = URI.create("http://localhost:8080/tasks");

    static HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static HttpRequest getTasks(URI uriBase,Integer query) {
            if (query == null) {
                return HttpRequest.newBuilder(uriBase)
                        .uri(uriBase)
                        .header("Content-Type", "application/json")
                        .GET()
                        .build();

            } else {
                URI uriQuery = URI.create(uriBase.toString() + "?" + query);
                return HttpRequest.newBuilder(uriBase)
                        .uri(uriQuery)
                        .header("Content-Type", "application/json")
                        .GET()
                        .build();
            }
    }

    public static HttpRequest createTask(URI uriBase,String body) {
        return HttpRequest.newBuilder(uriBase)
                .uri(uriBase)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    public static HttpRequest updateTask(URI uriBase,String body) {
        return HttpRequest.newBuilder(uriBase)
                .uri(uriBase)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    public static HttpRequest deleteTask(URI uriBase,Integer query) {
                    URI uriQuery = URI.create(uriBase.toString() + "?" + query);
            return HttpRequest.newBuilder(uriBase)
                    .uri(uriQuery)
                    .header("Content-Type", "application/json")
                    .DELETE()
                    .build();
    }

    public static String getResponse(HttpClient client,HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    public static void main(String[] args)  {
        System.out.println("1. Отправим запрос для получения всех задач");
        try {
            String responseOut = getResponse(client, getTasks(uriBase, null));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        System.out.println("");

        System.out.println("2. Отправим запрос для получения задачи с id = 1");
        try {
            String responseOut = getResponse(client, getTasks(uriBase, 1));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        System.out.println("");

        System.out.println("3. Отправим запрос для создания задачи с TaskName = MyNewTask_created");
        try {
            String responseOut = getResponse(client, createTask(uriBase, "{\n" + "\"taskName\": \"MyNewTask4_created\"\n" + "}"));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        try {
            String responseOut = getResponse(client, getTasks(uriBase, null));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        System.out.println("");

        System.out.println("4. Отправим запрос для изменения задачи с id = 2");
        try {
            String responseOut = getResponse(client, updateTask(uriBase, "{\"taskId\":2,\"taskName\":\"MyTask2_edited\"}"));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        try {
            String responseOut = getResponse(client, getTasks(uriBase, null));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        System.out.println("");

        System.out.println("5. Отправим запрос для удаления задачи с id = 1");
        try {
            String responseOut = getResponse(client, deleteTask(uriBase, 1));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        try {
            String responseOut = getResponse(client, getTasks(uriBase, null));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }
        System.out.println("");

        System.out.println("6. Отправим ошибочный запрос для поиска задачи с id = 12");
        try {
            String responseOut = getResponse(client, getTasks(uriBase, 12));
            System.out.println(responseOut);
        } catch (Exception e) {
            System.out.println("Произошло непоправимое" + e.getMessage());
        }

    }


}
