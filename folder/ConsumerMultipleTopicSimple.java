//package training.exchange;
//
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//
//import org.json.simple.JSONArray;
//import org.json.simple.JSONObject;
//import org.json.simple.JSONValue;
//
//import training.properties.Properties;
//
//public class ConsumerMultipleTopicSimple {
//    private static final String AUTH =
//            "Basic " + Base64.getEncoder()
//                    .encodeToString((Properties.agent_id + ":" + Properties.agent_credentials)
//                            .getBytes(StandardCharsets.UTF_8));
//
//    public static void main(String[] args) throws Exception {
//        HttpClient client = HttpClient.newBuilder()
//                .cookieHandler(new java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL))
//                .build();
//
//        /* 1. CSRF token */
//        HttpRequest csrfReq = HttpRequest.newBuilder()
//                .uri(URI.create(Properties.spaceBase + "/resources/v1/application/CSRF"))
//                .header("Authorization", AUTH)
//                .GET()
//                .build();
//        HttpResponse<String> csrfResp = client.send(csrfReq, HttpResponse.BodyHandlers.ofString());
//        String csrfJson = csrfResp.body();
//        System.out.println("CSRF raw response: " + csrfJson);
//
//        JSONObject csrfRoot = (JSONObject) JSONValue.parse(csrfJson);
//        if (csrfRoot == null || !csrfRoot.containsKey("csrf")) {
//            throw new RuntimeException("Invalid CSRF JSON structure: " + csrfJson);
//        }
//        String csrf = (String) ((JSONObject) csrfRoot.get("csrf")).get("value");
//        System.out.println("🗝️ CSRF token = " + csrf);
//
//        /* 2. Search all EngItems */
//        String url = Properties.spaceBase + "/resources/v1/modeler/dseng/dseng:EngItem/search";
//
//        HttpRequest req = HttpRequest.newBuilder()
//                .uri(URI.create(url))
//                .header("Authorization", AUTH)
//                .header("Content-Type", "application/json")
//                .header("ENO_CSRF_TOKEN", csrf)
//                .header("SecurityContext", Properties.secCtx)
//                .GET()
//                .build();
//
//        try {
//            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
//            System.out.println("Response status: " + resp.statusCode());
//            System.out.println("Response headers: " + resp.headers().map());
//            System.out.println("Response body: " + resp.body());
//
//            // Filter and convert response to JSON format
//            JSONArray filteredData = filterAndConvertData(resp.body());
//            System.out.println("Filtered data in JSON format: " + filteredData.toJSONString());
//        } catch (Exception e) {
//            System.err.println("Error during request: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    private static JSONArray filterAndConvertData(String responseBody) {
//        // Parse the JSON response
//        JSONObject responseObj = (JSONObject) JSONValue.parse(responseBody);
//        
//        // Extract the 'member' array from the JSON response
//        JSONArray jsonArray = (JSONArray) responseObj.get("member");
//        JSONArray filteredArray = new JSONArray();
//
//        // Iterate through the JSON array and filter based on the 'state' field
//        for (Object obj : jsonArray) {
//            JSONObject jsonObject = (JSONObject) obj;
//            String state = (String) jsonObject.get("state");
//
//            // Check if the state is 'RELEASED' or 'FROZEN'
//            if ("RELEASED".equalsIgnoreCase(state) || "FROZEN".equalsIgnoreCase(state)) {
//                filteredArray.add(jsonObject);
//            }
//        }
//
//        return filteredArray;
//    }
//        }
//
//package training.exchange;
//
//import java.io.BufferedWriter;
//import java.io.File;
//import java.io.FileWriter;
//import java.io.IOException;
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.nio.charset.StandardCharsets;
//import java.util.Base64;
//import java.util.UUID;
//
//import org.json.simple.JSONArray;
//import org.json.simple.JSONObject;
//import org.json.simple.JSONValue;
//
//import training.properties.Properties;
//
//public class ConsumerMultipleTopicSimple {
//    private static final String AUTH =
//        "Basic " + Base64.getEncoder()
//                .encodeToString((Properties.agent_id + ":" + Properties.agent_credentials)
//                        .getBytes(StandardCharsets.UTF_8));
//
//    public static void main(String[] args) throws Exception {
//        JSONArray allData = getAllItems();
//        JSONArray filtered = filterByState(allData);
//
//        System.out.println("\n🔍 All Engineering Items (raw):");
//        System.out.println(allData.toJSONString());
//
//        System.out.println("\n✅ Filtered Items (RELEASED / FROZEN only):");
//        System.out.println(filtered.toJSONString());
//
//        // Write filtered items to a file
//        String projectPath = System.getProperty("user.dir");
//        String folderName = projectPath + File.separator + "Download";
//        File folder = new File(folderName);
//        if (!folder.exists()) {
//            folder.mkdir();
//            System.out.println("Created folder: " + folderName);
//        }
//
//        String fileName = folderName + File.separator + "filtered_items_" + UUID.randomUUID().toString() + ".txt";
//        writeToFile(filtered.toJSONString(), fileName);
//
//        System.out.println("\n📝 Filtered items written to file: " + fileName);
//    }
//
//    public static JSONArray getAllItems() throws Exception {
//        HttpClient client = HttpClient.newBuilder()
//                .cookieHandler(new java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL))
//                .build();
//
//        // Step 1: Get CSRF token
//        HttpRequest csrfReq = HttpRequest.newBuilder()
//                .uri(URI.create(Properties.spaceBase + "/resources/v1/application/CSRF"))
//                .header("Authorization", AUTH)
//                .GET()
//                .build();
//        HttpResponse<String> csrfResp = client.send(csrfReq, HttpResponse.BodyHandlers.ofString());
//        JSONObject csrfRoot = (JSONObject) JSONValue.parse(csrfResp.body());
//        if (csrfRoot == null || !csrfRoot.containsKey("csrf")) {
//            throw new RuntimeException("Invalid CSRF JSON structure: " + csrfResp.body());
//        }
//        String csrf = (String) ((JSONObject) csrfRoot.get("csrf")).get("value");
//        System.out.println("🗝️ CSRF token = " + csrf);
//
//        // Step 2: Fetch EngItems
//        String url = Properties.spaceBase + "/resources/v1/modeler/dseng/dseng:EngItem/search";
//        HttpRequest req = HttpRequest.newBuilder()
//                .uri(URI.create(url))
//                .header("Authorization", AUTH)
//                .header("Content-Type", "application/json")
//                .header("ENO_CSRF_TOKEN", csrf)
//                .header("SecurityContext", Properties.secCtx)
//                .GET()
//                .build();
//
//        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
//        System.out.println("🌐 API call status: " + resp.statusCode());
//
//        JSONObject responseObj = (JSONObject) JSONValue.parse(resp.body());
//        JSONArray jsonArray = (JSONArray) responseObj.get("member");
//
//        if (jsonArray == null) return new JSONArray();
//        return jsonArray;
//    }
//
//    public static JSONArray filterByState(JSONArray items) {
//        JSONArray filtered = new JSONArray();
//        for (Object obj : items) {
//            JSONObject jsonObject = (JSONObject) obj;
//            String state = (String) jsonObject.get("state");
//            if ("RELEASED".equalsIgnoreCase(state) || "FROZEN".equalsIgnoreCase(state)) {
//                filtered.add(jsonObject);
//            }
//        }
//        return filtered;
//    }
//
//    private static void writeToFile(String content, String fileName) {
//        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
//            writer.write(content);
//            System.out.println("Data written to file: " + fileName);
//        } catch (IOException e) {
//            System.err.println("Error writing to file: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}

package training.exchange;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;

import training.properties.Properties;

public class ConsumerMultipleTopicSimple {

    private static final String AUTH =
            "Basic " + Base64.getEncoder()
                    .encodeToString((Properties.agent_id + ":" + Properties.agent_credentials)
                            .getBytes(StandardCharsets.UTF_8));

    public static void main(String[] args) throws Exception {
        JSONArray allData = getAllItems();

        System.out.println("\n🌐 Security Context used: " + Properties.secCtx);
        System.out.println("\n🔍 All Engineering Items (raw):");
        System.out.println(allData.toJSONString());

        JSONArray releasedItems = filterOnlyReleased(allData);

        if (releasedItems.isEmpty()) {
            System.out.println("\n❌ No released assemblies or parts found.");
        } else {
            System.out.println("\n✅ Released Engineering Items:");
            for (Object obj : releasedItems) {
                JSONObject item = (JSONObject) obj;
                System.out.println("→ Title: " + item.get("title")
                        + " | Owner: " + item.get("owner")
                        + " | ID: " + item.get("id"));
            }

            // Prepare output folder
            String folderName = System.getProperty("user.dir") + File.separator + "Download";
            new File(folderName).mkdirs();

            for (Object obj : releasedItems) {
                JSONObject item = (JSONObject) obj;
                String id = (String) item.get("id");
                String title = (String) item.get("title");

                System.out.println("\n📦 Expanding item: " + title + " (ID: " + id + ")");
                JSONObject expand = getExpandResponse(id);

                if (expand != null) {
                    String filePath = folderName + File.separator + "expand_response_" + id + ".json";
                    writeToFile(expand.toJSONString(), filePath);
                    System.out.println("✅ Expand response written: " + filePath);
                } else {
                    System.out.println("❌ Expand failed for: " + id);
                }
            }
        }
    }

    public static JSONArray getAllItems() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(new java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL))
                .build();

        // Step 1: Get CSRF Token
        HttpRequest csrfReq = HttpRequest.newBuilder()
                .uri(URI.create(Properties.spaceBase + "/resources/v1/application/CSRF"))
                .header("Authorization", AUTH)
                .GET()
                .build();
        HttpResponse<String> csrfResp = client.send(csrfReq, HttpResponse.BodyHandlers.ofString());
        JSONObject csrfRoot = (JSONObject) JSONValue.parse(csrfResp.body());

        if (csrfRoot == null || !csrfRoot.containsKey("csrf")) {
            throw new RuntimeException("Invalid CSRF JSON: " + csrfResp.body());
        }

        String csrf = (String) ((JSONObject) csrfRoot.get("csrf")).get("value");

        String url = Properties.spaceBase + "/resources/v1/modeler/dseng/dseng:EngItem/search";
        System.out.println("\n🌐 API Call URL: " + url);

        // Step 2: Build filter payload
        JSONObject body = new JSONObject();
        body.put("filter", "owner=='" + Properties.agent_id + "'");

        // Step 3: Make POST call
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", AUTH)
                .header("ENO_CSRF_TOKEN", csrf)
                .header("SecurityContext", Properties.secCtx)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString()))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() != 200) {
            System.err.println("Failed to fetch items: " + resp.body());
            return new JSONArray();
        }

        JSONObject responseObj = (JSONObject) JSONValue.parse(resp.body());
        JSONArray jsonArray = (JSONArray) responseObj.get("member");
        return (jsonArray != null) ? jsonArray : new JSONArray();
    }


    public static JSONArray filterOnlyReleased(JSONArray items) {
        JSONArray filtered = new JSONArray();
        for (Object obj : items) {
            JSONObject jsonObject = (JSONObject) obj;
            String state = (String) jsonObject.get("state");
            if ("RELEASED".equalsIgnoreCase(state)) {
                filtered.add(jsonObject);
            }
        }
        return filtered;
    }

    public static JSONObject getExpandResponse(String id) throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .cookieHandler(new java.net.CookieManager(null, java.net.CookiePolicy.ACCEPT_ALL))
                .build();

        // Get CSRF token
        HttpRequest csrfReq = HttpRequest.newBuilder()
                .uri(URI.create(Properties.spaceBase + "/resources/v1/application/CSRF"))
                .header("Authorization", AUTH)
                .GET()
                .build();
        HttpResponse<String> csrfResp = client.send(csrfReq, HttpResponse.BodyHandlers.ofString());
        JSONObject csrfRoot = (JSONObject) JSONValue.parse(csrfResp.body());

        if (csrfRoot == null || !csrfRoot.containsKey("csrf")) {
            throw new RuntimeException("Invalid CSRF JSON: " + csrfResp.body());
        }

        String csrf = (String) ((JSONObject) csrfRoot.get("csrf")).get("value");

        String url = Properties.spaceBase + "/resources/v1/modeler/dseng/dseng:EngItem/" + id + "/expand";

        JSONObject body = new JSONObject();
        body.put("expandDepth", 1);
        body.put("withPath", true);
        body.put("type_filter_bo", new JSONArray() {{ add("VPMReference"); }});
        body.put("type_filter_rel", new JSONArray() {{ add("VPMInstance"); }});

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", AUTH)
                .header("ENO_CSRF_TOKEN", csrf)
                .header("SecurityContext", Properties.secCtx)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toJSONString()))
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() != 200) {
            System.err.println("Expand failed for " + id + ": " + resp.body());
            return null;
        }

        return (JSONObject) JSONValue.parse(resp.body());
    }

    private static void writeToFile(String content, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(content);
        } catch (IOException e) {
            System.err.println("❌ File write failed: " + e.getMessage());
        }
    }
}
