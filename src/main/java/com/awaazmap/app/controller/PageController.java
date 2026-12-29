
package com.awaazmap.app.controller;

import com.awaazmap.app.model.User;
import com.awaazmap.app.service.UserService;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class PageController {

    private final UserService service;

    public PageController(UserService service) {
        this.service = service;
    }

    // MODULE ITEM
    private static Map<String, String> item(
            String slug, String title, String desc) {

        Map<String, String> m = new LinkedHashMap<>();
        m.put("slug", slug);
        m.put("title", title);
        m.put("description", desc);

        return m;
    }

    // MODULE DATA
    private static final Map<String, Map<String, Object>> MODULES =
            new LinkedHashMap<>();

    static {

        MODULES.put("women-safety", module(
                "Women Safety",
                "Safety tools, trusted support and public-space awareness.",
                "♡",
                List.of(
                        item("emergency-sos", "Emergency SOS", "Emergency contact workflow and help information."),
                        item("report-unsafe-place", "Report Unsafe Place", "Submit a location-based concern."),
                        item("safety-map", "Safety Map", "Explore verified community safety reports."),
                        item("safe-route-suggestions", "Safe Route Suggestions", "Review routes using verified public reports."),
                        item("trusted-circle", "Trusted Circle", "Manage trusted contacts."),
                        item("nearby-police-stations", "Nearby Police Stations", "Find nearby police stations."),
                        item("community-help", "Community Help", "Find community support information."),
                        item("my-safety-reports", "My Safety Reports", "Review submitted safety reports.")
                )));

        MODULES.put("healthcare", module(
                "Healthcare",
                "Health awareness and access to nearby care resources.",
                "✚",
                List.of(
                        item("nearby-hospitals", "Nearby Hospitals", "Find hospitals and healthcare centres."),
                        item("ambulance-assistance", "Ambulance Assistance", "View emergency guidance."),
                        item("first-aid-guide", "First Aid Guide", "Read first-aid information."),
                        item("health-awareness", "Health Awareness", "Explore health awareness articles."),
                        item("basic-symptom-guide", "Basic Symptom Guide", "General educational information."),
                        item("health-notifications", "Health Notifications", "View health reminders.")
                )));

        MODULES.put("explore-map", module(
                "Explore Map",
                "Explore community information and verified location reports.",
                "⌖",
                List.of(
                        item("live-location", "Live Location", "Choose whether to share your location."),
                        item("nearby-reports", "Nearby Reports", "Browse reports around a selected area."),
                        item("verified-issues", "Verified Issues", "View verified reports."),
                        item("map-filters", "Map Filters", "Filter information by category."),
                        item("search-places", "Search Places", "Search for a place or area.")
                )));

        MODULES.put("community", module(
                "Community & Awaaz",
                "Raise your voice and support community action.",
                "◉",
                List.of(
                        item("voice-reporting", "Voice-Based Reporting", "Prepare a report using speech-to-text."),
                        item("community-discussions", "Community Discussions", "Explore community conversations."),
                        item("support-a-report", "Support a Report", "Support a community concern."),
                        item("suggestions-feedback", "Suggestions & Feedback", "Share ideas and feedback."),
                        item("polls-updates", "Polls & Updates", "View community polls and announcements.")
                )));

        MODULES.put("agriculture", module(
                "Agriculture",
                "Useful crop, weather, soil and farming information.",
                "♧",
                List.of(
                        item("crop-information", "Crop Information", "Explore crop growing information."),
                        item("seasonal-crops", "Seasonal Crops", "Browse crops by season."),
                        item("weather-updates", "Weather Updates", "View area-based weather information."),
                        item("soil-information", "Soil Information", "Read soil information."),
                        item("farming-guidance", "Farming Guidance", "Explore farming practices.")
                )));

        MODULES.put("crop-scanner", module(
                "AI Crop Scanner",
                "A guided interface for crop image assessment.",
                "✧",
                List.of(
                        item("scan-crop", "Scan Crop", "Start a crop photo assessment."),
                        item("upload-crop-image", "Upload Crop Image", "Choose a crop image."),
                        item("disease-detection", "Disease Detection", "Review possible crop issues."),
                        item("suggested-crop-care", "Suggested Crop Care", "Read crop-care suggestions."),
                        item("scan-history", "Scan History", "Review previous crop assessments.")
                )));
    }

    private static Map<String, Object> module(
            String title,
            String description,
            String icon,
            List<Map<String, String>> items) {

        Map<String, Object> m = new LinkedHashMap<>();

        m.put("title", title);
        m.put("description", description);
        m.put("icon", icon);
        m.put("items", items);

        return m;
    }

    // LOGIN CHECK
    private boolean signedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    // HOME
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // LOGIN
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // REGISTER
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // REGISTER USER
    @PostMapping("/register")
    public String doRegister(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            RedirectAttributes ra) {

        try {
            if (name.isBlank()) {
                throw new IllegalArgumentException("Please enter your full name.");
            }

            if (!phone.matches("[6-9][0-9]{9}")) {
                throw new IllegalArgumentException("Enter a valid 10-digit Indian mobile number.");
            }

            if (password.length() < 8) {
                throw new IllegalArgumentException("Password must contain at least 8 characters.");
            }

            service.register(name, email, phone, password);

            ra.addFlashAttribute("success", "Account created. Please log in.");

            return "redirect:/login";

        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    // LOGIN USER
    @PostMapping("/login")
    public String doLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes ra) {

        User user = service.authenticate(email, password);

        if (user == null) {
            ra.addFlashAttribute("error", "Email or password is incorrect.");
            return "redirect:/login";
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getName());

        return "redirect:/dashboard";
    }

    // DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("modules", MODULES);

        return "dashboard";
    }

    // LOGOUT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    // MAIN MODULE
    @GetMapping("/module/{name}")
    public String module(
            @PathVariable String name,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        Map<String, Object> selectedModule = MODULES.get(name);

        if (selectedModule == null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("moduleKey", name);
        model.addAttribute("module", selectedModule);
        model.addAttribute("userName", session.getAttribute("userName"));

        if (name.equals("community")) {
    return "community";
}
        return "module";
    }

    // SUBMODULE
    @GetMapping("/module/{name}/{submodule}")
    public String submodule(
            @PathVariable String name,
            @PathVariable String submodule,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        Map<String, Object> selectedModule = MODULES.get(name);

        if (selectedModule == null) {
            return "redirect:/dashboard";
        }

        @SuppressWarnings("unchecked")
        List<Map<String, String>> items =
                (List<Map<String, String>>) selectedModule.get("items");

        Map<String, String> selected = items.stream()
                .filter(x -> x.get("slug").equals(submodule))
                .findFirst()
                .orElse(null);

        if (selected == null) {
            return "redirect:/module/" + name;
        }

        model.addAttribute("moduleKey", name);
        model.addAttribute("module", selectedModule);
        model.addAttribute("submodule", selected);
        model.addAttribute("userName", session.getAttribute("userName"));

        if (name.equals("agriculture")) {
            switch (submodule) {
                case "crop-information":
                    return "crop-information";
                case "seasonal-crops":
                    return "seasonal-crops";
                case "weather-updates":
                    return "weather-updates";
                case "soil-information":
                    return "soil-information";
                case "farming-guidance":
                    return "farming-guidance";
            }
        }

        return "submodule";
    }

    // COMMUNITY VOICE REPORTING
    @GetMapping("/community/voice-reporting")
    public String voiceReporting(HttpSession session) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        return "voice-reporting";
    }
    // COMMUNITY DISCUSSIONS
@GetMapping("/community/discussions")
public String communityDiscussions(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-discussions";
}
// COMMUNITY COMMENTS
@GetMapping("/community/comments")
public String communityComments(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-comments";
}
// SUPPORT A REPORT
@GetMapping("/community/support-report")
public String supportReport(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-support";
}
// SUGGESTIONS AND FEEDBACK
@GetMapping("/community/feedback")
public String communityFeedback(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-feedback";
}
// COMMUNITY POLLS
@GetMapping("/community/polls")
public String communityPolls(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-polls";
}
// COMMUNITY VALIDATION
@GetMapping("/community/validation")
public String communityValidation(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-validation";
}
// MY COMMUNITY ACTIVITY
@GetMapping("/community/my-activity")
public String myCommunityActivity(HttpSession session) {

    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "community-activity";
}

@GetMapping("/module/crop-scanner")
public String cropScanner(HttpSession session) {
    if (!signedIn(session)) {
        return "redirect:/login";
    }

    return "crop-scanner";
}


    // REPORT PAGE
    @GetMapping("/report")
    public String report(HttpSession session) {
        return signedIn(session) ? "report" : "redirect:/login";
    }

    // SUBMIT REPORT
    @PostMapping("/report")
    public String submitReport(
            @RequestParam String category,
            @RequestParam String location,
            @RequestParam String description,
            RedirectAttributes ra,
            HttpSession session) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        if (category.isBlank() || location.isBlank() || description.isBlank()) {
            ra.addFlashAttribute("error", "Please complete all required fields.");
            return "redirect:/report";
        }

        ra.addFlashAttribute(
                "success",
                "Your report form was submitted in this prototype UI. Backend storage and tracking still need to be connected."
        );

        return "redirect:/report";
    }

    // CROP DETAILS
    @GetMapping("/crop/{cropName}")
    public String cropDetails(
            @PathVariable String cropName,
            @RequestParam(defaultValue = "crop-information") String from,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        String selectedCrop = cropName.toLowerCase(Locale.ROOT);

        Map<String, String> cropDescriptions = Map.ofEntries(
                Map.entry("rice", "An important cereal crop grown mainly during the Kharif season."),
                Map.entry("maize", "A versatile cereal crop used for food, fodder and industry."),
                Map.entry("groundnut", "An important oilseed crop grown in warm conditions."),
                Map.entry("wheat", "A major Rabi cereal crop grown in cool weather."),
                Map.entry("gram", "An important pulse crop and source of plant protein."),
                Map.entry("mustard", "An oilseed crop grown during the winter season."),
                Map.entry("watermelon", "A summer fruit crop that needs warm conditions."),
                Map.entry("cucumber", "A short-duration crop commonly grown in warm weather."),
                Map.entry("muskmelon", "A summer fruit crop grown in suitable warm conditions.")
        );

        if (!cropDescriptions.containsKey(selectedCrop)) {
            return "redirect:/module/agriculture/crop-information";
        }

        model.addAttribute("cropName", selectedCrop);
        model.addAttribute("description", cropDescriptions.get(selectedCrop));

        // Determine the correct previous page
        String backPage = "seasonal-crops".equals(from)
                ? "seasonal-crops"
                : "crop-information";

        model.addAttribute("backPage", backPage);

        return "crop-details";
    }

    // WEATHER DETAILS
    @GetMapping("/weather/{type}")
    public String weatherDetails(
            @PathVariable String type,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        String selectedType = type.toLowerCase(Locale.ROOT);

        List<String> weatherTypes = List.of(
                "temperature", "humidity", "rainfall", "wind"
        );

        if (!weatherTypes.contains(selectedType)) {
            return "redirect:/module/agriculture/weather-updates";
        }

        model.addAttribute("weatherType", selectedType);

        return "weather-details";
    }

    // SOIL DETAILS
    @GetMapping("/soil/{type}")
    public String soilDetails(
            @PathVariable String type,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        String selectedSoil = type.toLowerCase(Locale.ROOT);

        List<String> soilTypes = List.of(
                "alluvial", "black", "red",
                "laterite", "sandy", "clayey"
        );

        if (!soilTypes.contains(selectedSoil)) {
            return "redirect:/module/agriculture/soil-information";
        }

        model.addAttribute("soilType", selectedSoil);

        return "soil-details";
    }

    // FARMING GUIDANCE DETAILS
    @GetMapping("/farming/{topic}")
    public String farmingDetails(
            @PathVariable String topic,
            HttpSession session,
            Model model) {

        if (!signedIn(session)) {
            return "redirect:/login";
        }

        String selectedTopic = topic.toLowerCase(Locale.ROOT);

        List<String> topics = List.of(
                "land-preparation",
                "seed-selection",
                "irrigation",
                "fertilizer",
                "pest-management",
                "harvesting"
        );

        if (!topics.contains(selectedTopic)) {
            return "redirect:/module/agriculture/farming-guidance";
        }

        model.addAttribute("topic", selectedTopic);

        return "farming-details";
    }
}
