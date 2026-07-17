package io.github.plaguewzk.qfnuplusbackend.service;

import io.github.plaguewzk.qfnujavaapi.model.grade.CourseGrade;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeQuery;
import io.github.plaguewzk.qfnujavaapi.model.grade.GradeReport;

import java.util.List;

/**
 * @author PlagueWZK
 */
public interface GradeService {

    /** 获取全部课程成绩（默认查询条件） */
    List<CourseGrade> getGradeList();

    /** 按条件查询课程成绩 */
    List<CourseGrade> getGradeList(GradeQuery query);

    /** 获取完整成绩报告（默认查询条件） */
    GradeReport getGradeReport();

    /** 按条件获取完整成绩报告 */
    GradeReport getGradeReport(GradeQuery query);
}
