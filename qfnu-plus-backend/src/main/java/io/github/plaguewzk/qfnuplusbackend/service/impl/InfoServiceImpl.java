package io.github.plaguewzk.qfnuplusbackend.service.impl;

import io.github.plaguewzk.qfnuplusbackend.context.ClientContext;
import io.github.plaguewzk.qfnuplusbackend.service.InfoService;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import io.github.plaguewzk.qfnujavaapi.model.notification.Notification;
import io.github.plaguewzk.qfnujavaapi.model.student.StudentInfo;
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
}
