package com.saml.idp.web;

import com.saml.idp.config.SamlIdpProperties;
import com.saml.idp.saml.SamlResponseFactory;
import com.saml.idp.web.SsoLaunchRequest.AttributeEntry;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class IdpLauncherController {

    private final SamlResponseFactory samlResponseFactory;
    private final SamlIdpProperties properties;

    public IdpLauncherController(SamlResponseFactory samlResponseFactory, SamlIdpProperties properties) {
        this.samlResponseFactory = samlResponseFactory;
        this.properties = properties;
    }

    @GetMapping({"/", "/IdPLauncher"})
    public String launcher(Model model) {
        model.addAttribute("form", defaultForm());
        model.addAttribute("presetUsers", SampleData.users());
        model.addAttribute("presetGroups", SampleData.groups());
        return "idp-launcher";
    }

    @PostMapping("/IdPLauncher")
    public String launchSso(@ModelAttribute("form") SsoLaunchRequest form, Model model) {
        if (form.getServiceProviderUrl() == null || form.getServiceProviderUrl().isBlank()) {
            model.addAttribute("error", "Service Provider URL is required.");
            model.addAttribute("form", form);
            model.addAttribute("presetUsers", SampleData.users());
            model.addAttribute("presetGroups", SampleData.groups());
            return "idp-launcher";
        }

        String samlResponse = samlResponseFactory.createBase64EncodedResponse(form);
        model.addAttribute("acsUrl", form.getServiceProviderUrl().trim());
        model.addAttribute("samlResponse", samlResponse);
        model.addAttribute("relayState", form.getTarget() != null ? form.getTarget() : "");
        return "sso-post";
    }

    @PostMapping("/IdPLauncher/load-sample")
    public String loadSample(
            @ModelAttribute("form") SsoLaunchRequest form,
            @RequestParam("sample") String sample,
            Model model) {
        Map<String, String> attrs = SampleData.resolve(sample);
        if (attrs != null) {
            applyAttributes(form, attrs);
        }
        model.addAttribute("form", form);
        model.addAttribute("presetUsers", SampleData.users());
        model.addAttribute("presetGroups", SampleData.groups());
        return "idp-launcher";
    }

    private SsoLaunchRequest defaultForm() {
        SsoLaunchRequest form = new SsoLaunchRequest();
        form.setIssuer(properties.getDefaultIssuer());
        form.setAudience(properties.getDefaultAudience());
        form.setRecipient(properties.getDefaultRecipient());
        form.setAssertionExpirationMinutes(properties.getAssertionExpirationMinutes());

        List<String> defaultAttributeNames = List.of(
                "UserID", "Username", "UserFirstName", "UserLastName", "UserDisplayName",
                "UserEmail", "UserPhone", "UserFax",
                "GroupID", "GroupName", "GroupAddress1", "GroupAddress2",
                "GroupCity", "GroupState", "GroupZip", "GroupPhone", "GroupFax");
        for (String name : defaultAttributeNames) {
            AttributeEntry entry = new AttributeEntry();
            entry.setName(name);
            form.getAttributes().add(entry);
        }
        return form;
    }

    private static void applyAttributes(SsoLaunchRequest form, Map<String, String> values) {
        for (AttributeEntry entry : form.getAttributes()) {
            if (values.containsKey(entry.getName())) {
                entry.setValue(values.get(entry.getName()));
            }
        }
    }
}
