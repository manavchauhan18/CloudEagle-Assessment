package com.cloudeagle.dropbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class DropboxBusinessDemo {
    
    private static final Logger logger = LoggerFactory.getLogger(DropboxBusinessDemo.class);
    
    public static void main(String[] args) {
        System.out.println("=== CloudEagle Dropbox Business API Integration Demo ===\n");

        ConfigManager config = new ConfigManager();

        if (!config.hasCredentials()) {
            System.out.println("❌ Dropbox credentials not configured!");
            System.out.println();
            System.out.println("Please configure your credentials in one of these ways:");
            System.out.println();
            System.out.println("1. Update config.properties file:");
            System.out.println("   dropbox.client.id=your_app_key_here");
            System.out.println("   dropbox.client.secret=your_app_secret_here");
            System.out.println();
            System.out.println("2. Set environment variables:");
            System.out.println("   export DROPBOX_CLIENT_ID=your_app_key_here");
            System.out.println("   export DROPBOX_CLIENT_SECRET=your_app_secret_here");
            System.out.println();
            System.out.println("3. Use system properties:");
            System.out.println("   -Ddropbox.client.id=your_app_key_here");
            System.out.println("   -Ddropbox.client.secret=your_app_secret_here");
            System.out.println();
            System.out.println("Get your credentials from: https://www.dropbox.com/developers/apps");
            return;
        }
        
        System.out.println();
        
        DropboxBusinessClient client = new DropboxBusinessClient(config.getClientId(), config.getClientSecret());
        
        try {

            System.out.println("Step 1: OAuth2 Authorization");
            String[] scopes = config.getScopes();
            String authUrl = client.getAuthorizationUrl(scopes);
            System.out.println("Please visit the following URL to authorize the application:");
            System.out.println(authUrl);
            System.out.println();

            System.out.println("Step 2: Authorization Code");
            System.out.print("Enter the authorization code from the callback URL: ");
            Scanner scanner = new Scanner(System.in);
            String authCode = scanner.nextLine().trim();
            
            if (authCode.isEmpty()) {
                System.out.println("No authorization code provided. Exiting...");
                return;
            }

            System.out.println("\nStep 3: Getting Access Token");
            String accessToken = client.getAccessToken(authCode);
            System.out.println("✓ Successfully obtained access token");

            System.out.println("Access Token: " + accessToken);

            System.out.println("\nStep 4: Retrieving Team Information");
            DropboxBusinessClient.TeamInfo teamInfo = client.getTeamInfo(accessToken);
            System.out.println("✓ Team Information Retrieved:");
            System.out.println("  Team Name: " + teamInfo.getName());
            System.out.println("  Team ID: " + teamInfo.getTeamId());
            System.out.println("  Licensed Users: " + teamInfo.getNumLicensedUsers());
            System.out.println("  Provisioned Users: " + teamInfo.getNumProvisionedUsers());

            System.out.println("\nStep 5: Retrieving Team Members");
            String membersResponse = client.getTeamMembers(accessToken);
            System.out.println("✓ Team Members Retrieved:");

            ObjectMapper mapper = new ObjectMapper();
            JsonNode membersData = mapper.readTree(membersResponse);
            JsonNode members = membersData.get("members");
            
            if (members != null && members.isArray()) {
                System.out.println("  Total Members: " + members.size());

                int displayCount = Math.min(5, members.size());
                for (int i = 0; i < displayCount; i++) {
                    JsonNode member = members.get(i);
                    JsonNode profile = member.get("profile");
                    System.out.println("  Member " + (i + 1) + ":");
                    System.out.println("    Email: " + profile.get("email").asText());
                    System.out.println("    Name: " + profile.get("name").get("display_name").asText());
                    System.out.println("    Status: " + profile.get("status").get(".tag").asText());
                }
                
                if (members.size() > displayCount) {
                    System.out.println("  ... and " + (members.size() - displayCount) + " more members");
                }
            }

            System.out.println("\nStep 6: Retrieving Audit Logs");
            String auditLogs = client.getTeamAuditLogs(accessToken);
            System.out.println("✓ Audit Logs Retrieved");

            ObjectMapper auditMapper = new ObjectMapper();
            JsonNode auditData = auditMapper.readTree(auditLogs);
            JsonNode events = auditData.get("events");
            
            if (events != null && events.isArray()) {
                System.out.println("  Total Events: " + events.size());

                int loginCount = 0;
                for (JsonNode event : events) {
                    JsonNode eventType = event.get("event_type");
                    if (eventType != null && "login_success".equals(eventType.get(".tag").asText())) {
                        loginCount++;
                    }
                }
                System.out.println("  Login Events: " + loginCount);
            }
            
            System.out.println("\n=== Demo Completed Successfully ===");
            System.out.println("All Dropbox Business APIs have been successfully tested!");
            
        } catch (Exception e) {
            logger.error("Demo failed", e);
            System.err.println("Demo failed: " + e.getMessage());
            System.err.println("Please check your credentials and network connection.");
        }
    }
}
