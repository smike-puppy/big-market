package cn.bugstack.domain.strategy.service.chain;

import cn.bugstack.domain.strategy.model.valobj.StrategyAwardVO;

public interface ILogicChain {
    public ILogicChain next();
    public ILogicChain appendNext(ILogicChain next);
    public StrategyAwardVO logic(Long strategyId,String userId);
}
