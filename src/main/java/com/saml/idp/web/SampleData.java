package com.saml.idp.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class SampleData {

    private SampleData() {
    }

    static List<Map.Entry<String, String>> users() {
        return List.of(
                Map.entry("user1", "User 1 (Heywood Floyd)"),
                Map.entry("user2", "User 2 (Dr. David Chandra)"),
                Map.entry("user3", "User 3 (Rakesh Chandrasehkar)"));
    }

    static List<Map.Entry<String, String>> groups() {
        return List.of(
                Map.entry("group1", "Group 1 (CMM)"),
                Map.entry("group2", "Group 2 (Gorb)"),
                Map.entry("group3", "Group 3 (Spraynard Group)"));
    }

    static Map<String, String> resolve(String key) {
        return switch (key) {
            case "user1" -> map(
                    "UserID", "123456",
                    "Username", "user_1",
                    "UserFirstName", "Heywood",
                    "UserLastName", "Floyd",
                    "UserEmail", "user_1@bar.net",
                    "UserPhone", "(614) 555-5555",
                    "UserFax", "(614) 555-6666");
            case "user2" -> map(
                    "UserID", "456789",
                    "Username", "user_2",
                    "UserDisplayName", "Dr. David Chandra",
                    "UserEmail", "user_2@bar.net",
                    "UserPhone", "(614) 555-5555",
                    "UserFax", "(614) 555-6666");
            case "user3" -> map(
                    "UserID", "789234",
                    "Username", "user_3",
                    "UserFirstName", "Rakesh",
                    "UserLastName", "Chandrasehkar",
                    "UserEmail", "user_3@bar.net",
                    "UserPhone", "(614) 555-5555",
                    "UserFax", "(614) 555-6666");
            case "group1" -> map(
                    "GroupID", "23174296",
                    "GroupName", "CMM",
                    "GroupAddress1", "E. Chestnut St.",
                    "GroupAddress2", "Ste 100",
                    "GroupCity", "Columbus",
                    "GroupState", "OH",
                    "GroupZip", "43212",
                    "GroupPhone", "(614) 555-6666",
                    "GroupFax", "(614) 555-6666");
            case "group2" -> map(
                    "GroupID", "34897612",
                    "GroupName", "Gorb",
                    "GroupAddress1", "W. Market St.",
                    "GroupAddress2", "0",
                    "GroupCity", "Columbus",
                    "GroupState", "OH",
                    "GroupZip", "43212",
                    "GroupPhone", "(614) 555-3333",
                    "GroupFax", "(614) 555-4444");
            case "group3" -> map(
                    "GroupID", "89652387",
                    "GroupName", "Spraynard Group",
                    "GroupAddress1", "Wonk Ave.",
                    "GroupAddress2", "Ste 23",
                    "GroupCity", "Columbus",
                    "GroupState", "OH",
                    "GroupZip", "43212",
                    "GroupPhone", "(614) 555-7777",
                    "GroupFax", "(614) 555-6666");
            default -> null;
        };
    }

    private static Map<String, String> map(String... pairs) {
        Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put(pairs[i], pairs[i + 1]);
        }
        return result;
    }
}
