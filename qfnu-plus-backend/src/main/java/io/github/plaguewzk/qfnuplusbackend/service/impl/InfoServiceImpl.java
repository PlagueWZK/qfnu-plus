package io.github.plaguewzk.qfnuplusbackend.service.impl;

import io.github.plaguewzk.qfnuplusbackend.context.ClientContext;
import io.github.plaguewzk.qfnuplusbackend.service.InfoService;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import io.github.plaguewzk.qfnujavaapi.model.course.CourseTable;
import io.github.plaguewzk.qfnujavaapi.model.course.Term;
import io.github.plaguewzk.qfnujavaapi.model.exam.ExamSchedule;
import io.github.plaguewzk.qfnujavaapi.model.exam.ExamScheduleQuery;
import io.github.plaguewzk.qfnujavaapi.model.notification.Notification;
import io.github.plaguewzk.qfnujavaapi.model.student.StudentInfo;
import io.github.plaguewzk.qfnujavaapi.service.CourseService;
import io.github.plaguewzk.qfnujavaapi.service.ExamScheduleService;
import io.github.plaguewzk.qfnujavaapi.service.NotificationService;
import io.github.plaguewzk.qfnujavaapi.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author PlagueWZK
 */
@Service
public class InfoServiceImpl implements InfoService {

    private static final Logger log = LoggerFactory.getLogger(InfoServiceImpl.class);

    @Override
    public StudentInfo getStudentInfo() {
        QFNUClient client = ClientContext.get();
        StudentService studentService = client.service(StudentService.class);
        StudentInfo info = studentService.getStudentInfo();
        log.info("获取学生信息成功: {}", info.name());
        return info;
    }

    @Override
    public List<Notification> getNotificationList() {
        QFNUClient client = ClientContext.get();
        NotificationService notificationService = client.service(NotificationService.class);
        List<Notification> notifications = notificationService.getList();
        log.info("获取通知列表成功, 共 {} 条", notifications.size());
        return notifications;
    }

    @Override
    public CourseTable getCourseTable() {
        QFNUClient client = ClientContext.get();
        CourseService courseService = client.service(CourseService.class);
        CourseTable table = courseService.getCurrentCourseTable();
        log.info("获取当前课表成功, 共 {} 门课", table.courses().size());
        return table;
    }

    @Override
    public CourseTable getCourseTable(Term term, int week) {
        QFNUClient client = ClientContext.get();
        CourseService courseService = client.service(CourseService.class);
        CourseTable table = courseService.getCourseTable(term, week);
        log.info("获取课表成功: {} 第{}周, 共 {} 门课", term, week, table.courses().size());
        return table;
    }

    // ========== 考试安排 ==========

    @Override
    public List<ExamSchedule> getExamSchedules() {
        QFNUClient client = ClientContext.get();
        ExamScheduleService examService = client.service(ExamScheduleService.class);
        List<ExamSchedule> exams = examService.getExamSchedules();
        log.info("获取考试安排成功, 共 {} 场", exams.size());
        return exams;
    }

    @Override
    public List<ExamSchedule> getExamSchedules(Term term) {
        QFNUClient client = ClientContext.get();
        ExamScheduleService examService = client.service(ExamScheduleService.class);
        ExamScheduleQuery query = ExamScheduleQuery.builder()
                .xnxqid(term)
                .build();
        List<ExamSchedule> exams = examService.getExamSchedules(query);
        log.info("获取考试安排成功: {} 共 {} 场", term, exams.size());
        return exams;
    }

}
