package io.github.plaguewzk.qfnuplusbackend.service.impl;

import io.github.plaguewzk.qfnuplusbackend.context.ClientContext;
import io.github.plaguewzk.qfnuplusbackend.service.GradeService;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import io.github.plaguewzk.qfnujavaapi.model.grade.CourseGrade;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeQuery;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author PlagueWZK
 */
@Service
public class GradeServiceImpl implements GradeService {

    private static final Logger log = LoggerFactory.getLogger(GradeServiceImpl.class);

    @Override
    public List<CourseGrade> getGradeList() {
        return getGradeList(GradeQuery.defaultQuery());
    }

    @Override
    public List<CourseGrade> getGradeList(GradeQuery query) {
        QFNUClient client = ClientContext.get();
        io.github.plaguewzk.qfnujavaapi.service.GradeService gradeService =
                client.service(io.github.plaguewzk.qfnujavaapi.service.GradeService.class);
        List<CourseGrade> grades = gradeService.getGradeList(query);
        log.info("获取成绩列表成功, 共 {} 门", grades.size());
        return grades;
    }

    @Override
    public GradeReport getGradeReport() {
        return getGradeReport(GradeQuery.defaultQuery());
    }

    @Override
    public GradeReport getGradeReport(GradeQuery query) {
        QFNUClient client = ClientContext.get();
        io.github.plaguewzk.qfnujavaapi.service.GradeService gradeService =
                client.service(io.github.plaguewzk.qfnujavaapi.service.GradeService.class);
        GradeReport report = gradeService.getGradeReport(query);
        log.info("获取成绩报告成功, GPA: {}, 课程数: {}", report.averageCreditGradePoint(), report.totalCourseCount());
        return report;
    }
}
