import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws Exception {
        String endpoint = "http://localhost:8080/api/v1/weather/hanoi";
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request,HttpResponse.BodyHandlers.ofString());

        System.out.println(response.statusCode());
        System.out.println(response.body());

        // test 10 request tuan tu 
        long startTime = System.nanoTime();  
        
        for (int i = 1; i<=10; i++){
            HttpResponse<String> responseMulti = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Request" + i + " - status" + responseMulti.statusCode());
            
        }
        
        long endTime = System.nanoTime();
        long totalTimeMs = (endTime - startTime) / 1_000_000;
        System.out.println("total time sync" + totalTimeMs + "ms");
        
        // test thread pool 10 
        long startThreadPoolTime = System.nanoTime();
        
        ExecutorService executor = Executors.newFixedThreadPool(10);
        for(int i = 1; i <=10; i++){
            int requestNumber = i;
            executor.submit(() ->{
                try{
                    HttpResponse<String> result = client.send(request, HttpResponse.BodyHandlers.ofString());
                    System.out.println(Thread.currentThread().getName() +" - Request " + requestNumber +" - status " + result.statusCode());
                } catch (Exception E){
                    System.out.println("Request " + requestNumber + "failed: " + E.getMessage());
                }
                
            }) ;
        }
        
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        
        long totalThreadPoolTime = (System.nanoTime() - startThreadPoolTime) / 1_000_000;
        System.out.println("Total concurrent time" + totalThreadPoolTime +"ms");
    }
}