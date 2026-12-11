package com.agencypilot.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AgencyController {
    @Value("${app.ai.api-key:}") private String apiKey;
    @Value("${app.ai.model:gpt-4o-mini}") private String model;
    private final List<Map<String,Object>> content = new CopyOnWriteArrayList<>();
    private final List<Map<String,Object>> campaigns = new CopyOnWriteArrayList<>(List.of(
        Map.of("id",1,"name","Winter product awareness","channel","Instagram","status","Active","progress",72),
        Map.of("id",2,"name","Customer education series","channel","LinkedIn","status","Planning","progress",35),
        Map.of("id",3,"name","Community engagement","channel","Facebook","status","Review","progress",88)
    ));

    @GetMapping("/health") public Map<String,String> health() { return Map.of("status","ok","service","AgencyPilot AI API"); }
    @GetMapping("/overview") public Map<String,Object> overview() {
        long pending = content.stream().filter(x -> "PENDING".equals(x.get("status"))).count();
        return Map.of("campaigns",campaigns.size(),"drafts",content.size(),"pendingApprovals",pending,"published",content.stream().filter(x -> "PUBLISHED".equals(x.get("status"))).count());
    }
    @GetMapping("/campaigns") public List<Map<String,Object>> campaigns() { return campaigns; }
    @GetMapping("/content") public List<Map<String,Object>> listContent() { return content; }

    @PostMapping("/content/generate") public ResponseEntity<?> generate(@Valid @RequestBody GenerateRequest request) {
        String prompt = "Create one practical social media post for this client. Return concise copy with a suggested hashtag line. Client: " + request.clientName() + ". Brand context: " + request.brandContext() + ". Platform: " + request.platform() + ". Campaign goal: " + request.goal() + ". Tone: " + request.tone() + ". Do not invent prices, results, testimonials or factual claims.";
        String draft;
        boolean aiGenerated = false;
        try {
            if (apiKey != null && !apiKey.isBlank()) {
                Map<?,?> response = RestClient.create().post().uri("https://api.openai.com/v1/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION,"Bearer " + apiKey).contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("model",model,"messages",List.of(Map.of("role","user","content",prompt)),"temperature",0.7))
                    .retrieve().body(Map.class);
                List<?> choices = (List<?>) response.get("choices");
                Map<?,?> first = (Map<?,?>) choices.get(0);
                Map<?,?> message = (Map<?,?>) first.get("message");
                draft = String.valueOf(message.get("content")); aiGenerated = true;
            } else {
                draft = "✨ " + request.goal() + " starts with the right next step.\n\nAt " + request.clientName() + ", we're focused on helping our community with thoughtful solutions and useful information. Tell us what matters most to you in the comments.\n\n#Community #" + request.platform().replaceAll("[^A-Za-z]","");
            }
        } catch (Exception ex) { return ResponseEntity.status(502).body(Map.of("error","AI provider request failed. Check the API key, model and provider status.")); }
        Map<String,Object> item = new LinkedHashMap<>(); item.put("id",UUID.randomUUID().toString()); item.put("client",request.clientName()); item.put("platform",request.platform()); item.put("goal",request.goal()); item.put("text",draft); item.put("status","PENDING"); item.put("aiGenerated",aiGenerated); item.put("createdAt",Instant.now().toString());
        content.add(0,item); return ResponseEntity.ok(item);
    }
    @PostMapping("/content/{id}/approve") public ResponseEntity<?> approve(@PathVariable String id) { return updateStatus(id,"APPROVED"); }
    @PostMapping("/content/{id}/publish") public ResponseEntity<?> publish(@PathVariable String id) { return updateStatus(id,"PUBLISHED"); }
    @PostMapping("/content/{id}/reject") public ResponseEntity<?> reject(@PathVariable String id) { return updateStatus(id,"REJECTED"); }
    private ResponseEntity<?> updateStatus(String id,String status) {
        Optional<Map<String,Object>> found = content.stream().filter(x -> id.equals(x.get("id"))).findFirst();
        if (found.isEmpty()) return ResponseEntity.notFound().build();
        found.get().put("status",status); return ResponseEntity.ok(found.get());
    }
    public record GenerateRequest(@NotBlank String clientName,@NotBlank String brandContext,@NotBlank String platform,@NotBlank String goal,@NotBlank String tone) {}
}
