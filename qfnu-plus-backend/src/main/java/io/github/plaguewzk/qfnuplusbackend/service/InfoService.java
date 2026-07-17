package io.github.plaguewzk.qfnuplusbackend.service;

import io.github.plaguewzk.qfnujavaapi.model.course.CourseTable;
import io.github.plaguewzk.qfnujavaapi.model.course.Term;
import io.github.plaguewzk.qfnujavaapi.model.exam.ExamSchedule;
import io.github.plaguewzk.qfnujavaapi.model.notification.Notification;
import io.github.plaguewzk.qfnujavaapi.model.student.StudentInfo;

import java.util.List;

/**
 * @author PlagueWZK
 */
public interface InfoService {

    StudentInfo getStudentInfo();

    List<Notification> getNotificationList();

    CourseTable getCourseTable();

    CourseTable getCourseTable(Term term, int week);

    List<ExamSchedule> getExamSchedules();

    List<ExamSchedule> getExamSchedules(Term term);
}
