package com.wmy.mianshipingtai.job.once;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.wmy.mianshipingtai.esdao.QuestionEsDao;
import com.wmy.mianshipingtai.model.dto.question.QuestionEsDTO;
import com.wmy.mianshipingtai.model.entity.Question;
import com.wmy.mianshipingtai.service.QuestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全量同步题目到 es
 * <p>
 * 按 id 游标分页读取（每页 500 条），不用 offset 分页，避免深分页越查越慢，也避免一次性把全表读进内存。
 *
 */
// todo 取消注释开启任务（需要重建索引时再打开，避免每次启动都全量同步）
//@Component
@Slf4j
public class FullSyncQuestionToEs implements CommandLineRunner {

    @Resource
    private QuestionService questionService;

    @Resource
    private QuestionEsDao questionEsDao;

    private static final int PAGE_SIZE = 500;

    @Override
    public void run(String... args) {
        long total = 0;
        long lastId = 0;
        log.info("FullSyncQuestionToEs start");
        while (true) {
            // 按 id 升序，从上一页的最大 id 之后继续取
            LambdaQueryWrapper<Question> wrapper = Wrappers.lambdaQuery(Question.class)
                    .gt(Question::getId, lastId)
                    .orderByAsc(Question::getId)
                    .last("limit " + PAGE_SIZE);
            List<Question> questionList = questionService.list(wrapper);
            if (CollUtil.isEmpty(questionList)) {
                break;
            }
            //转为ES实体类
            List<QuestionEsDTO> questionEsDTOList = questionList.stream()
                    .map(QuestionEsDTO::objToDto)
                    .collect(Collectors.toList());
            questionEsDao.saveAll(questionEsDTOList);
            lastId = questionList.get(questionList.size() - 1).getId();
            total += questionList.size();
            log.info("synced {}, lastId {}", total, lastId);
            // 不足一页说明已经读完
            if (questionList.size() < PAGE_SIZE) {
                break;
            }
        }
        log.info("FullSyncQuestionToEs end, total {}", total);
    }
}
