package com.cloudeagle.dropbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class DropboxBusinessClient {
    
    private static final Logger logger = LoggerFactory.getLogger(DropboxBusinessClient.class);

    private static final String AUTH_URL = "https://www.dropbox.com/oauth2/authorize";
    private static final String TOKEN_URL = "https://api.dropboxapi.com/oauth2/token";
    private static final String REDIRECT_URI = "http://localhost:8080/callback";

    private static final String TEAM_INFO_URL = "https://api.dropboxapi.com/2/team/get_info";
    private static final String TEAM_MEMBERS_URL = "https://api.dropboxapi.com/2/team/members/list";
    private static final String TEAM_LOG_URL = "https://api.dropboxapi.com/2/team_log/get_events";
    
    private final String clientId;
    private final String clientSecret;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    public DropboxBusinessClient(String clientId, String clientSecret) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.httpClient = HttpClients.createDefault();
        this.objectMapper = new ObjectMapper();
    }

    public String getAuthorizationUrl(String... scopes) {
        try {
            StringBuilder url = new StringBuilder(AUTH_URL);
            url.append("?response_type=code");
            url.append("&client_id=").append(URLEncoder.encode(clientId, StandardCharsets.UTF_8));
            url.append("&redirect_uri=").append(URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8));
            url.append("&scope=").append(URLEncoder.encode(String.join(" ", scopes), StandardCharsets.UTF_8));
            return url.toString();
        } catch (Exception e) {
            logger.error("Error generating authorization URL", e);
            throw new RuntimeException("Failed to generate authorization URL", e);
        }
    }

    public String getAccessToken(String authorizationCode) {
        try {
            HttpPost request = new HttpPost(TOKEN_URL);
            request.setHeader("Content-Type", "application/x-www-form-urlencoded");
            
            String requestBody = String.format(
                "code=%s&grant_type=authorization_code&client_id=%s&client_secret=%s&redirect_uri=%s",
                URLEncoder.encode(authorizationCode, StandardCharsets.UTF_8),
                URLEncoder.encode(clientId, StandardCharsets.UTF_8),
                URLEncoder.encode(clientSecret, StandardCharsets.UTF_8),
                URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8)
            );
            
            request.setEntity(new StringEntity(requestBody));
            
            HttpResponse response = httpClient.execute(request);
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            
            if (response.getStatusLine().getStatusCode() == 200) {
                JsonNode jsonResponse = objectMapper.readTree(responseBody);
                return jsonResponse.get("access_token").asText();
            } else {
                logger.error("Failed to get access token. Response: {}", responseBody);
                throw new RuntimeException("Failed to get access token: " + responseBody);
            }
        } catch (Exception e) {
            logger.error("Error getting access token", e);
            throw new RuntimeException("Failed to get access token", e);
        }
    }

    public TeamInfo getTeamInfo(String accessToken) {
        try {
            HttpPost request = new HttpPost(TEAM_INFO_URL);
            request.setHeader("Authorization", "Bearer " + accessToken);
            request.setHeader("Content-Type", "application/json");

            request.setEntity(new StringEntity("{}", StandardCharsets.UTF_8));

            HttpResponse response = httpClient.execute(request);
            String responseBody = EntityUtils.toString(response.getEntity());

            if (response.getStatusLine().getStatusCode() == 200) {
                JsonNode jsonResponse = objectMapper.readTree(responseBody);
                TeamInfo teamInfo = new TeamInfo();
                teamInfo.setName(jsonResponse.get("name").asText());
                teamInfo.setTeamId(jsonResponse.get("team_id").asText());
                teamInfo.setNumLicensedUsers(jsonResponse.get("num_licensed_users").asLong());
                teamInfo.setNumProvisionedUsers(jsonResponse.get("num_provisioned_users").asLong());
                return teamInfo;
            } else {
                throw new RuntimeException("Failed to get team info: " + responseBody);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to get team info", e);
        }
    }

    public String getTeamMembers(String accessToken) {
        try {
            HttpPost request = new HttpPost(TEAM_MEMBERS_URL);
            request.setHeader("Authorization", "Bearer " + accessToken);
            request.setHeader("Content-Type", "application/json");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("limit", 100);
            requestBody.put("include_removed", false);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            request.setEntity(new StringEntity(jsonBody));
            
            HttpResponse response = httpClient.execute(request);
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            
            if (response.getStatusLine().getStatusCode() == 200) {
                JsonNode jsonResponse = objectMapper.readTree(responseBody);
                int memberCount = jsonResponse.get("members").size();
                logger.info("Retrieved {} team members", memberCount);
                return responseBody;
            } else {
                logger.error("Failed to get team members. Response: {}", responseBody);
                throw new RuntimeException("Failed to get team members: " + responseBody);
            }
            
        } catch (Exception e) {
            logger.error("Error getting team members", e);
            throw new RuntimeException("Failed to get team members", e);
        }
    }

    public String getTeamAuditLogs(String accessToken) {
        try {
            HttpPost request = new HttpPost(TEAM_LOG_URL);
            request.setHeader("Authorization", "Bearer " + accessToken);
            request.setHeader("Content-Type", "application/json");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("limit", 100);

            Map<String, Object> categoryFilter = new HashMap<>();
            categoryFilter.put(".tag", "logins");
            requestBody.put("category", categoryFilter);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            request.setEntity(new StringEntity(jsonBody));
            
            HttpResponse response = httpClient.execute(request);
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            
            if (response.getStatusLine().getStatusCode() == 200) {
                logger.info("Retrieved team audit logs");
                return responseBody;
            } else {
                logger.error("Failed to get audit logs. Response: {}", responseBody);
                throw new RuntimeException("Failed to get audit logs: " + responseBody);
            }
            
        } catch (Exception e) {
            logger.error("Error getting audit logs", e);
            throw new RuntimeException("Failed to get audit logs", e);
        }
    }

    public static class TeamInfo {
        private String name;
        private String teamId;
        private Long numLicensedUsers;
        private Long numProvisionedUsers;
        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getTeamId() { return teamId; }
        public void setTeamId(String teamId) { this.teamId = teamId; }
        
        public Long getNumLicensedUsers() { return numLicensedUsers; }
        public void setNumLicensedUsers(Long numLicensedUsers) { this.numLicensedUsers = numLicensedUsers; }
        
        public Long getNumProvisionedUsers() { return numProvisionedUsers; }
        public void setNumProvisionedUsers(Long numProvisionedUsers) { this.numProvisionedUsers = numProvisionedUsers; }
        
        @Override
        public String toString() {
            return String.format("TeamInfo{name='%s', teamId='%s', numLicensedUsers=%d, numProvisionedUsers=%d}",
                    name, teamId, numLicensedUsers, numProvisionedUsers);
        }
    }
}
