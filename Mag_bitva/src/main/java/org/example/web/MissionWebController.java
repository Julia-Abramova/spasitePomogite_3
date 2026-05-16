package org.example.web;

import org.example.model.Mission;
import org.example.service.MissionArchiveService;
import org.example.service.MissionImportException;
import org.example.service.MissionImportService;
import org.example.service.MissionReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MissionWebController {

    private final MissionArchiveService archiveService;
    private final MissionImportService importService;
    private final MissionReportService reportService;

    public MissionWebController(
            MissionArchiveService archiveService,
            MissionImportService importService,
            MissionReportService reportService
    ) {
        this.archiveService = archiveService;
        this.importService = importService;
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/missions";
    }

    @GetMapping("/missions")
    public String list(Model model) {
        model.addAttribute("missions", archiveService.findAll());
        return "missions/list";
    }

    @GetMapping("/missions/upload")
    public String uploadForm() {
        return "missions/upload";
    }

    @PostMapping("/missions/upload")
    public String upload(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Mission mission = importService.importMission(file);
            redirectAttributes.addFlashAttribute(
                    "success",
                    "Миссия " + mission.getMissionId() + " сохранена в архиве"
            );
            return "redirect:/missions/" + mission.getId();
        } catch (MissionImportException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/missions/upload";
        }
    }

    @GetMapping("/missions/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("mission", archiveService.findById(id));
        return "missions/details";
    }

    @GetMapping("/missions/{id}/report")
    public String report(
            @PathVariable Long id,
            @RequestParam(defaultValue = "text") String format,
            Model model
    ) {
        String normalizedFormat = reportService.normalizeFormat(format);
        model.addAttribute("mission", archiveService.findById(id));
        model.addAttribute("format", normalizedFormat);
        model.addAttribute("report", reportService.createReport(id, normalizedFormat));
        return "missions/report";
    }

    @PostMapping("/missions/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Mission mission = archiveService.findById(id);
        archiveService.deleteById(id);
        redirectAttributes.addFlashAttribute(
                "success",
                "Миссия " + mission.getMissionId() + " удалена из архива"
        );
        return "redirect:/missions";
    }
}
