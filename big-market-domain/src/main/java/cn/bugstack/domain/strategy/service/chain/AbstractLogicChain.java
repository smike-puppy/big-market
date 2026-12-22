package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.model.valobj.StrategyAwardVO;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractLogicChain implements ILogicChain{
    private ILogicChain next;
    @Override
    public ILogicChain next() {
        return next;
    }

    @Override
    public ILogicChain appendNext(ILogicChain next) {
        this.next=next;
        return next;
    }

    @Override
    public  abstract StrategyAwardVO logic(Long strategyId, String userId);

}
