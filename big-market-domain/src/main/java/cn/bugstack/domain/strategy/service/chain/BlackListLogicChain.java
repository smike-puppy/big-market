package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.model.entity.RuleActionEntity;
import cn.bugstack.domain.strategy.model.entity.RuleMatterEntity;
import cn.bugstack.domain.strategy.model.valobj.RuleLogicCheckTypeVO;
import cn.bugstack.domain.strategy.model.valobj.StrategyAwardVO;
import cn.bugstack.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.domain.strategy.service.rule.factory.DefaultLogicFactory;
import cn.bugstack.types.common.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Component(value=Constants.RULE_BLACKLIST)
@Scope("prototype")
public class BlackListLogicChain extends AbstractLogicChain{
    @Autowired
    IStrategyRepository repository;
    @Override
    public StrategyAwardVO logic(Long strategyId, String userId) {
        RuleMatterEntity ruleMatterEntity = RuleMatterEntity
                .builder()
                .strategyId(strategyId)
                .userId(userId)
                .ruleModel(DefaultLogicChainFactory.LogicModel.RULE_BLACKLIST.getCode())
                .build();
        log.info("规则过滤-黑名单 userId:{} strategyId:{} ruleModel:{}", ruleMatterEntity.getUserId(), ruleMatterEntity.getStrategyId(), ruleMatterEntity.getRuleModel());



        // 查询规则值配置
        String ruleValue = repository.queryStrategyRuleValue(ruleMatterEntity.getStrategyId(), ruleMatterEntity.getAwardId(), ruleMatterEntity.getRuleModel());
        if(ruleValue==null || ruleValue.isEmpty()){
            return next().logic(strategyId,userId);
        }
        String[] splitRuleValue = ruleValue.split(Constants.COLON);

        Integer awardId = Integer.parseInt(splitRuleValue[0]);

        // 过滤其他规则
        String[] userBlackIds = splitRuleValue[1].split(Constants.SPLIT);
        for (String userBlackId : userBlackIds) {
            if (userId.equals(userBlackId)) {
                log.info("用户{}已被黑名单过滤，返回不值钱奖品{}",userId,awardId);
                return StrategyAwardVO.
                        builder()
                        .awardId(awardId)
                        .ruleModel(DefaultLogicChainFactory.LogicModel.RULE_BLACKLIST.getCode())
                        .build();
            }
        }

        return next().logic(strategyId,userId);
    }
}
