package io.github.plaguewzk.qfnuplusbackend.controller;

import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnuplusbackend.service.InfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author PlagueWZK
 */
@RestController
@RequestMapping("/api/v1/info")
public class InfoController {

    private final InfoService infoService;

    public InfoController(InfoService infoService) {
        this.infoService = infoService;
    }

    @GetMapping("/student")
    public Result getStudentInfo() {
        return Result.success(infoService.getStudentInfo());
    }

    @GetMapping("/notifications")
    public Result getNotificationList() {
        return Result.success(infoService.getNotificationList());
    }
}
