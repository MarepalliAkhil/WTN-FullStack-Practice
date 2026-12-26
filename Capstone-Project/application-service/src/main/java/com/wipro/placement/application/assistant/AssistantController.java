package com.wipro.placement.application.assistant;

import com.wipro.placement.application.security.AuthUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Placement assistant", description = "The students' chat assistant: jobs, eligibility, applications, statistics and skills from the portal's data")
@RestController
@RequestMapping("/assistant")
public class AssistantController {

    public record ChatRequest(@Schema(example = "Which jobs am I eligible for?")
                              @NotBlank(message = "Type a question")
                              @Size(max = 500, message = "A question can be at most 500 characters") String message) {
    }

    private final AssistantService service;
    private final GeminiClient gemini;

    public AssistantController(AssistantService service, GeminiClient gemini) {
        this.service = service;
        this.gemini = gemini;
    }

    @Operation(summary = "Ask the assistant (STUDENT). source = built-in (from the portal's data) or gemini")
    @PostMapping("/chat")
    public AssistantService.Reply chat(@Valid @RequestBody ChatRequest request, @AuthenticationPrincipal AuthUser user) {
        return service.chat(user, request.message());
    }

    @Operation(summary = "Is the optional AI (Gemini) switched on?")
    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("ai", gemini.enabled(), "model", gemini.enabled() ? gemini.model() : "");
    }

    @Operation(summary = "The skills the assistant knows (public: suggestions in the registration and profile forms, learning plans on the apply page)")
    @GetMapping("/skills")
    public List<SkillCatalog.Skill> skills() {
        return SkillCatalog.all();
    }
}
