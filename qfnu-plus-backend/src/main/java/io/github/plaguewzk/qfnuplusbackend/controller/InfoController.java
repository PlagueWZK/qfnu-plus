package io.github.plaguewzk.qfnuplusbackend.controller;

import io.github.plaguewzk.qfnujavaapi.model.course.Term;
import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnuplusbackend.service.InfoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @GetMapping("/courses")
    public Result getCurrentCourseTable() {
        return Result.success(infoService.getCourseTable());
    }

    @GetMapping("/courses/{term}/{week}")
    public Result getCourseTable(@PathVariable String term, @PathVariable int week) {
        return Result.success(infoService.getCourseTable(Term.parse(term), week));
    }

    // ========== 考试安排 ==========

    @GetMapping("/exams")
    public Result getExamSchedules() {
        return Result.success(infoService.getExamSchedules());
    }

    @GetMapping("/exams/{term}")
    public Result getExamSchedules(@PathVariable String term) {
        return Result.success(infoService.getExamSchedules(Term.parse(term)));
    }
}
