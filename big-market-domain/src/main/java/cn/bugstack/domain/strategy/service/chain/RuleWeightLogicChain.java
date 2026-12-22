package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.model.entity.RuleActionEntity;
import cn.bugstack.domain.strategy.model.entity.RuleMatterEntity;
import cn.bugstack.domain.strategy.model.valobj.RuleLogicCheckTypeVO;
import cn.bugstack.domain.strategy.model.valobj.StrategyAwardVO;
import cn.bugstack.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.domain.strategy.service.armory.StrategyArmoryDispatch;
import cn.bugstack.domain.strategy.service.rule.factory.DefaultLogicFactory;
import cn.bugstack.types.common.Constants;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.framework.qual.CFComment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.*;

@Component(value=Constants.RULE_WEIGHT)
@Scope("prototype")
@Slf4j
public class RuleWeightLogicChain extends AbstractLogicChain {
    @Autowired
    private IStrategyRepository repository;
    @Autowired
    private StrategyArmoryDispatch strategyDispatch;
    private Integer userScore=5600;
    public StrategyAwardVO logic(Long strategyId, String userId) {
        RuleMatterEntity ruleMatterEntity = RuleMatterEntity.builder()
                .strategyId(strategyId)
                .userId(userId)
                .ruleModel(DefaultLogicChainFactory.LogicModel.RULE_WIGHT.getCode())
                .build();
        log.info("规则过滤-权重范围 userId:{} strategyId:{} ruleModel:{}", ruleMatterEntity.getUserId(), ruleMatterEntity.getStrategyId(), ruleMatterEntity.getRuleModel());


        String ruleValue = repository.queryStrategyRuleValue(ruleMatterEntity.getStrategyId(), ruleMatterEntity.getAwardId(), ruleMatterEntity.getRuleModel());

        // 1. 根据用户ID查询用户抽奖消耗的积分值，本章节我们先写死为固定的值。后续需要从数据库中查询。
        Map<Long, String> analyticalValueGroup = getAnalyticalValue(ruleValue);
        if (null == analyticalValueGroup || analyticalValueGroup.isEmpty()) {
            return next().logic(strategyId,userId);
        }

        // 2. 转换Keys值，并默认排序
        List<Long> analyticalSortedKeys = new ArrayList<>(analyticalValueGroup.keySet());
        Collections.sort(analyticalSortedKeys);

        // 3. 找出最小符合的值，也就是【4500 积分，能找到 4000:102,103,104,105】、【5000 积分，能找到 5000:102,103,104,105,106,107】
        Long nextValue = analyticalSortedKeys.stream()
                .filter(key -> userScore >= key)
                .max(Long::compareTo)
                .orElse(null);
        String ruleWeightValueKey=analyticalValueGroup.get(nextValue);
        if (null != nextValue) {
            Integer awardId = strategyDispatch.getRandomAwardId(strategyId, ruleWeightValueKey);
            log.info("用户已积攒积分{},对应区奖池{}抽奖，抽中奖品awardId{}",userScore,ruleWeightValueKey,awardId);
            return StrategyAwardVO.builder().
                    awardId(awardId)
                    .ruleModel(DefaultLogicChainFactory.LogicModel.RULE_WIGHT.getCode())
                    .build();
        }

        return next().logic(strategyId,userId);
    }
    private Map<Long, String> getAnalyticalValue(String ruleValue) {
        String[] ruleValueGroups = ruleValue.split(Constants.SPACE);
        Map<Long, String> ruleValueMap = new HashMap<>();
        for (String ruleValueKey : ruleValueGroups) {
            // 检查输入是否为空
            if (ruleValueKey == null || ruleValueKey.isEmpty()) {
                return ruleValueMap;
            }
            // 分割字符串以获取键和值
            String[] parts = ruleValueKey.split(Constants.COLON);
            if (parts.length != 2) {
                throw new IllegalArgumentException("rule_weight rule_rule invalid input format" + ruleValueKey);
            }
            ruleValueMap.put(Long.parseLong(parts[0]), ruleValueKey);
        }
        return ruleValueMap;
    }
}
