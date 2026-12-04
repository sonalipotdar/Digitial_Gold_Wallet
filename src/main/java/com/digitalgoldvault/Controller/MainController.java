package com.digitalgoldvault.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class MainController {
    @GetMapping("/home")
    public String index() { return "redirect:/"; }

    @GetMapping("/modules/{member}")
    public String module(@PathVariable("member") String member, Model model) {
        String key = switch (member) {
            case "aravinth", "kavya", "srishti" -> "users";
            case "altamash" -> "branches";
            case "sonali" -> "vendors";
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
        String title = switch (key) {
            case "users" -> "Users";
            case "branches" -> "Vendor Branches";
            default -> "Vendors";
        };
        model.addAttribute("moduleKey", key);
        model.addAttribute("moduleTitle", title);
        model.addAttribute("memberName", Character.toUpperCase(member.charAt(0)) + member.substring(1));
        return "module";
    }
}
