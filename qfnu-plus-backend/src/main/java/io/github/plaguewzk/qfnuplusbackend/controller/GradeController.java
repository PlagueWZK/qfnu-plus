package io.github.plaguewzk.qfnuplusbackend.controller;

import io.github.plaguewzk.qfnujavaapi.model.course.Term;
import io.github.plaguewzk.qfnujavaapi.model.grade.CourseNature;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeDisplayMode;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeQuery;
import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnuplusbackend.service.GradeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author PlagueWZK
 */
@RestController
@RequestMapping("/api/v1/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @GetMapping
    public Result getGradeList(@RequestParam(required = false) String startSemester,
                               @RequestParam(required = false) String courseNature,
                               @RequestParam(required = false) String courseName,
                               @RequestParam(required = false) String displayMode) {
        GradeQuery query = buildQuery(startSemester, courseNature, courseName, displayMode);
        return Result.success(gradeService.getGradeList(query));
    }

    @GetMapping("/report")
    public Result getGradeReport(@RequestParam(required = false) String startSemester,
                                  @RequestParam(required = false) String courseNature,
                                  @RequestParam(required = false) String courseName,
                                  @RequestParam(required = false) String displayMode) {
        GradeQuery query = buildQuery(startSemester, courseNature, courseName, displayMode);
        return Result.success(gradeService.getGradeReport(query));
    }

    private GradeQuery buildQuery(String startSemester, String courseNature,
                                   String courseName, String displayMode) {
        GradeQuery.Builder builder = GradeQuery.builder();
        if (startSemester != null && !startSemester.isBlank()) {
            builder.startSemester(Term.parse(startSemester));
        }
        if (courseNature != null && !courseNature.isBlank()) {
            builder.courseNature(CourseNature.fromDisplayName(courseNature));
        }
        if (courseName != null && !courseName.isBlank()) {
            builder.courseName(courseName);
        }
        if (displayMode != null && !displayMode.isBlank()) {
            if ("max".equalsIgnoreCase(displayMode)) {
                builder.displayMode(GradeDisplayMode.MAX);
            }
            // 默认 "all"，Builder 内部已设 xsfs="all"，无需显式设置
        }
        return builder.build();
    }
}
