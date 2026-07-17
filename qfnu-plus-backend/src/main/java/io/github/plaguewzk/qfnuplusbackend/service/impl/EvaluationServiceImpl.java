package io.github.plaguewzk.qfnuplusbackend.service.impl;

import io.github.plaguewzk.qfnuplusbackend.context.ClientContext;
import io.github.plaguewzk.qfnuplusbackend.service.EvaluationService;
import io.github.plaguewzk.qfnujavaapi.QFNUClient;
import io.github.plaguewzk.qfnujavaapi.model.evaluation.EvaluationEntry;
import io.github.plaguewzk.qfnujavaapi.model.evaluation.EvaluationResult;
import io.github.plaguewzk.qfnujavaapi.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author PlagueWZK
 */
@Service
public class EvaluationServiceImpl implements EvaluationService {

    private static final Logger log = LoggerFactory.getLogger(EvaluationServiceImpl.class);

    @Override
    public List<EvaluationEntry> getEvaluationList() {
        QFNUClient client = ClientContext.get();
        StudentService studentService = client.service(StudentService.class);
        List<EvaluationEntry> entries = studentService.getEvaluationList();
        log.info("获取评教入口列表成功, 共 {} 个", entries.size());
        return entries;
    }

    @Override
    public List<EvaluationResult> autoEvaluateAll(int entryIndex) {
        QFNUClient client = ClientContext.get();
        StudentService studentService = client.service(StudentService.class);
        List<EvaluationEntry> entries = studentService.getEvaluationList();
        if (entryIndex < 0 || entryIndex >= entries.size()) {
            log.warn("评教入口索引无效: {}, 可用范围 [0, {})", entryIndex, entries.size());
            return List.of();
        }
        EvaluationEntry entry = entries.get(entryIndex);
        List<EvaluationResult> results = studentService.autoEvaluateAll(entry);
        long successCount = results.stream().filter(EvaluationResult::success).count();
        log.info("一键评教完成: 入口#{}, 共 {} 门, 成功 {}", entryIndex, results.size(), successCount);
        return results;
    }

    @Override
    public void finalSubmitEvaluation(int entryIndex) {
        QFNUClient client = ClientContext.get();
        StudentService studentService = client.service(StudentService.class);
        List<EvaluationEntry> entries = studentService.getEvaluationList();
        if (entryIndex < 0 || entryIndex >= entries.size()) {
            log.warn("评教入口索引无效: {}, 可用范围 [0, {})", entryIndex, entries.size());
            return;
        }
        studentService.finalSubmit(entries.get(entryIndex));
        log.info("评教最终提交成功: 入口#{}", entryIndex);

    }
}
