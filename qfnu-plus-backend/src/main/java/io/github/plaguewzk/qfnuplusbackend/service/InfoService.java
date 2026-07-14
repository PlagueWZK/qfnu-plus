package io.github.plaguewzk.qfnuplusbackend.service;

import io.github.plaguewzk.qfnujavaapi.model.notification.Notification;
import io.github.plaguewzk.qfnujavaapi.model.student.StudentInfo;

import java.util.List;

/**
 * @author PlagueWZK
 */
public interface InfoService {

    /**
     * 获取当前登录用户的基本信息
     */
    StudentInfo getStudentInfo();

    /**
     * 获取当前登录用户的通知列表
     */
    List<Notification> getNotificationList();
}
