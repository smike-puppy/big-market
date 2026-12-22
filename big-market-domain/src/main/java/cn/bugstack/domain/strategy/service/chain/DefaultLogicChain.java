package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.model.valobj.StrategyAwardVO;
import cn.bugstack.domain.strategy.service.armory.IStrategyDispatch;
import cn.bugstack.domain.strategy.service.armory.StrategyArmoryDispatch;
import cn.bugstack.types.common.Constants;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Scope("prototype")
@Component(value= Constants.RULE_DEFAULT)
public class DefaultLogicChain extends AbstractLogicChain{
    @Resource
   public StrategyArmoryDispatch strategyArmoryDispatch;
    @Override
    public StrategyAwardVO logic(Long strategyId, String userId) {
        Integer awardId = strategyArmoryDispatch.getRandomAwardId(strategyId);
        log.info("执行默认抽奖，抽中奖品ID {}",awardId);
        return  StrategyAwardVO
                .builder()
                .awardId(awardId)
                .ruleModel(DefaultLogicChainFactory.LogicModel.RULE_DEFAULT.getCode())
                .build();
    }
}
