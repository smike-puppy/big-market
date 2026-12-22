package cn.bugstack.domain.strategy.model.valobj;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StrategyAwardVO {
    private Integer awardId;
    private String ruleModel;
    private String ruleModelValue;
}
