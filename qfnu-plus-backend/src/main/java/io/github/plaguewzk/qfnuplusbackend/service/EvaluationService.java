package io.github.plaguewzk.qfnuplusbackend.service;

import io.github.plaguewzk.qfnujavaapi.model.evaluation.EvaluationEntry;
import io.github.plaguewzk.qfnujavaapi.model.evaluation.EvaluationResult;

import java.util.List;

/**
 * @author PlagueWZK
 */
public interface EvaluationService {

    /** 获取待评价入口列表 */
    List<EvaluationEntry> getEvaluationList();

    /** 一键评完指定入口的所有课程 */
    List<EvaluationResult> autoEvaluateAll(int entryIndex);

    /** 最终提交评教（提交后不可修改） */
    void finalSubmitEvaluation(int entryIndex);
}
