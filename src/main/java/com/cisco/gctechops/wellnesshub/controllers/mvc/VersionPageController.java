package com.cisco.gctechops.wellnesshub.controllers.mvc;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class VersionPageController {

    @ModelAttribute("buildVersion")
    private String buildVersion(@Value("${build.version}") String buildVersion) {
        return buildVersion;
    }

    @GetMapping("/version")
    public String version() {
        return "version";
    }
}
