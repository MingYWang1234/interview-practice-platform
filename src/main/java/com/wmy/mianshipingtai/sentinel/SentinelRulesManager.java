package com.wmy.mianshipingtai.sentinel;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.degrade.circuitbreaker.CircuitBreakerStrategy;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Collections;

//sentinel限流熔断规则管理器
@Component
public class SentinelRulesManager {

    /**
     * 受保护资源：题目列表接口（按 IP 热点参数限流 + 熔断）
     */
    public static final String QUESTION_LIST_RESOURCE = "listQuestionVOByPage";

    /**
     * 受保护资源：题库列表接口（@SentinelResource 注解方式）
     */
    public static final String QUESTION_BANK_LIST_RESOURCE = "listQuestionBankVOByPage";

    @PostConstruct
    public void initRules() {
        initFlowRules();
        initDegradeRules();
    }

    /**
     * 限流规则
     */
    public void initFlowRules() {
        // 1. 接口级 QPS 限流：保护整个题目列表接口
        FlowRule qpsRule = new FlowRule(QUESTION_LIST_RESOURCE)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(100);
        FlowRuleManager.loadRules(Collections.singletonList(qpsRule));

        // 2. 热点参数限流：同一个 IP 每分钟最多访问 10 次
        ParamFlowRule rule = new ParamFlowRule(QUESTION_LIST_RESOURCE)
                .setParamIdx(0)
                .setCount(10)
                .setDurationInSec(60);
        ParamFlowRuleManager.loadRules(Collections.singletonList(rule));
    }

    // 降级规则

    public void initDegradeRules() {
        // 慢调用比例熔断：
        // count = 最大 RT（毫秒），超过它算慢调用
        // slowRatioThreshold = 慢调用比例阈值（0~1）
        // 统计时长 30 秒内请求数不少于 10，且 RT 超过 3000ms 的请求占比超过 20%，熔断 60 秒
        DegradeRule slowCallRule = new DegradeRule(QUESTION_LIST_RESOURCE)
                .setGrade(CircuitBreakerStrategy.SLOW_REQUEST_RATIO.getType())
                .setCount(3000)
                .setTimeWindow(60)
                .setStatIntervalMs(30 * 1000)
                .setMinRequestAmount(10)
                .setSlowRatioThreshold(0.2);

        // 异常比例熔断：统计时长 30 秒内请求数不少于 10，且异常率超过 10%，熔断 60 秒
        DegradeRule errorRateRule = new DegradeRule(QUESTION_LIST_RESOURCE)
                .setGrade(CircuitBreakerStrategy.ERROR_RATIO.getType())
                .setCount(0.1)
                .setTimeWindow(60)
                .setStatIntervalMs(30 * 1000)
                .setMinRequestAmount(10);

        // 题库列表接口（注解方式）配置同样的异常比例熔断
        DegradeRule bankErrorRateRule = new DegradeRule(QUESTION_BANK_LIST_RESOURCE)
                .setGrade(CircuitBreakerStrategy.ERROR_RATIO.getType())
                .setCount(0.1)
                .setTimeWindow(60)
                .setStatIntervalMs(30 * 1000)
                .setMinRequestAmount(10);

        // 加载规则
        DegradeRuleManager.loadRules(Arrays.asList(slowCallRule, errorRateRule, bankErrorRateRule));
    }
}
