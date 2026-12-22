package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.repository.IStrategyRepository;
import cn.bugstack.domain.strategy.model.entity.StrategyEntity;
import cn.bugstack.types.common.Constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Slf4j
@Service
public class DefaultLogicChainFactory {

    private final IStrategyRepository strategyRepository;
    private final ApplicationContext applicationContext;


    public DefaultLogicChainFactory(
            IStrategyRepository strategyRepository,
            ApplicationContext applicationContext) {

        this.strategyRepository = strategyRepository;
        this.applicationContext = applicationContext;
    }

    public ILogicChain openLogicChain(Long strategyId) {

        StrategyEntity strategy =
                strategyRepository.queryStrategyEntityByStrategyId(strategyId);

        String[] ruleModels = strategy.ruleModels();
        if(ruleModels==null || ruleModels.length==0){
            log.info("strategy"+strategyId +"没有配置的规则，走默认抽奖，只装配DefaultLogicChain");
            return applicationContext.getBean(Constants.RULE_DEFAULT,ILogicChain.class);
        }

        // TODO：由你完成责任链组装
        ILogicChain chainNode=null;
        ILogicChain first=null;
        for(int i=0;i<ruleModels.length;i++){
            ILogicChain bean = applicationContext.getBean(ruleModels[i], ILogicChain.class);
            if(i==0){
                first=bean;
                chainNode=bean;
            }else{
                chainNode=chainNode.appendNext(bean);

            }

        }
        chainNode.appendNext(applicationContext.getBean(Constants.RULE_DEFAULT,ILogicChain.class));
        log.info("责任链组装完成");
        return first;
    }

    @Getter
    @AllArgsConstructor
    public enum LogicModel {

        RULE_WIGHT("rule_weight","【抽奖前规则】根据抽奖权重返回可抽奖范围KEY"),
        RULE_BLACKLIST("rule_blacklist","【抽奖前规则】黑名单规则过滤，命中黑名单则直接返回"),
        RULE_DEFAULT("rule_default","【默认规则】所有前置规则校验都无法拦截，抽默认的奖池"),

        ;

        private final String code;
        private final String info;

    }
}