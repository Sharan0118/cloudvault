package com.example.cloudvault.controller;

import com.example.cloudvault.entity.FileData;
import com.example.cloudvault.service.ActivityLogService;
import com.example.cloudvault.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class FileController {

    private final FileService fileService;
    private final ActivityLogService activityLogService;

    public FileController(FileService fileService, ActivityLogService activityLogService) {
        this.fileService = fileService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String search,
                            @RequestParam(required = false) String category,
                            @RequestParam(required = false, defaultValue = "date-desc") String sort,
                            Model model,
                            HttpServletRequest request) {
        String baseUrl = request.getScheme() + "://" + request.getServerName()
                + ":" + request.getServerPort();

        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("files", fileService.searchFiles(search, category, sort));
        model.addAttribute("analytics", fileService.getStorageAnalytics());
        model.addAttribute("insights", fileService.getStorageInsights());
        model.addAttribute("activities", activityLogService.getRecentActivities());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("categoryFilter", category != null ? category : "all");
        model.addAttribute("sort", sort);
        return "dashboard";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload.");
            return "redirect:/dashboard";
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || !isAllowedType(fileName)) {
            redirectAttributes.addFlashAttribute("error",
                    "Invalid file type. Allowed: PDF, images, DOC, TXT, ZIP.");
            return "redirect:/dashboard";
        }
        try {
            FileData saved = fileService.uploadFile(file);
            String msg = "Uploaded \"" + saved.getFileName() + "\" v" + saved.getVersionNo();
            if (saved.isDeduplicated()) msg += " (deduplicated – storage saved!)";
            redirectAttributes.addFlashAttribute("success", msg + " successfully!");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Upload failed: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        try {
            FileData fileData = fileService.getById(id)
                    .orElseThrow(() -> new IOException("File not found"));
            Resource resource = fileService.loadAsResource(fileData);
            fileService.recordDownload(fileData);

            String encoded = URLEncoder.encode(fileData.getFileName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileData.getFileType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileData.getFileName()
                                    + "\"; filename*=UTF-8''" + encoded)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            FileData fileData = fileService.getById(id).orElse(null);
            fileService.deleteFile(id);
            if (fileData != null) {
                redirectAttributes.addFlashAttribute("success",
                        "Deleted \"" + fileData.getFileName() + "\" v" + fileData.getVersionNo());
            }
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Delete failed: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/share/{shareCode}")
    public String sharePage(@PathVariable String shareCode, Model model) {
        return fileService.getByShareCode(shareCode)
                .map(file -> {
                    fileService.logShareAccess(file);
                    model.addAttribute("file", file);
                    return "share";
                })
                .orElse("redirect:/");
    }

    @GetMapping("/share/{shareCode}/download")
    public ResponseEntity<Resource> shareDownload(@PathVariable String shareCode) {
        try {
            FileData fileData = fileService.getByShareCode(shareCode)
                    .orElseThrow(() -> new IOException("Invalid share link"));
            Resource resource = fileService.loadAsResource(fileData);
            fileService.recordDownload(fileData);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileData.getFileType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + fileData.getFileName() + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/preview/{id}")
    public String preview(@PathVariable Long id, Model model) {
        return fileService.getById(id)
                .map(file -> {
                    fileService.logPreview(file);
                    model.addAttribute("file", file);
                    if (file.isTextPreviewable()) {
                        try {
                            model.addAttribute("textContent", fileService.readTextContent(file));
                        } catch (IOException e) {
                            model.addAttribute("textContent", "Could not read file: " + e.getMessage());
                        }
                    }
                    return "preview";
                })
                .orElse("redirect:/dashboard");
    }

    @GetMapping("/preview/{id}/inline")
    public ResponseEntity<Resource> previewInline(@PathVariable Long id) {
        try {
            FileData fileData = fileService.getById(id)
                    .orElseThrow(() -> new IOException("File not found"));
            Resource resource = fileService.loadAsResource(fileData);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileData.getFileType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private boolean isAllowedType(String fileName) {
        String lower = fileName.toLowerCase();
        return lower.endsWith(".pdf")
                || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".gif") || lower.endsWith(".webp")
                || lower.endsWith(".txt")
                || lower.endsWith(".doc") || lower.endsWith(".docx")
                || lower.endsWith(".zip");
    }
}
