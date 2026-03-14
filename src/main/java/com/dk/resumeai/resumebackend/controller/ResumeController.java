package com.dk.resumeai.resumebackend.controller;

import com.dk.resumeai.resumebackend.model.dto.ResumeListItem;
import com.dk.resumeai.resumebackend.model.dto.ResumeResponse;
import com.dk.resumeai.resumebackend.model.entity.Resume;
import com.dk.resumeai.resumebackend.service.ResumeService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    /**
     * Returns a lightweight list of the authenticated user's resumes.
     * Each item includes core metadata and a compact score summary.
     * Heavy fields like {@code extractedText} and detailed score lists
     * are omitted — use {@code GET /api/resumes/{id}} for those.
     */
    @GetMapping
    public List<ResumeListItem> getMyResumes() {
        return resumeService.getMyResumes().stream()
                .map(ResumeListItem::fromEntity)
                .toList();
    }


    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponse> getResumeById(
            @PathVariable long id
    ){
        return ResponseEntity.ok(ResumeResponse.fromEntity(resumeService.getResumeById(id)));

    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "jobDescription", required = false) String jobDescription
    ) throws Exception {

        Resume resume = resumeService.uploadResume(file, jobDescription);

        return ResponseEntity.ok(ResumeResponse.fromEntity(resume));
    }
}

