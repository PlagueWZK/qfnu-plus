package io.github.plaguewzk.qfnuplusbackend.controller;

import io.github.plaguewzk.qfnuplusbackend.model.Result;
import io.github.plaguewzk.qfnuplusbackend.service.EvaluationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author PlagueWZK
 */
@RestController
@RequestMapping("/api/v1/evaluation")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping
    public Result getEvaluationList() {
        return Result.success(evaluationService.getEvaluationList());
    }

    @PostMapping("/auto/{entryIndex}")
    public Result autoEvaluateAll(@PathVariable int entryIndex) {
        return Result.success(evaluationService.autoEvaluateAll(entryIndex));
    }

    @PostMapping("/submit/{entryIndex}")
    public Result finalSubmitEvaluation(@PathVariable int entryIndex) {
        evaluationService.finalSubmitEvaluation(entryIndex);
        return Result.success("评教最终提交成功");
    }
}
