package cn.bugstack.test.domain;

import cn.bugstack.domain.strategy.service.armory.IStrategyArmory;
import cn.bugstack.domain.strategy.service.armory.IStrategyDispatch;
import cn.bugstack.infrastructure.persistent.redis.IRedisService;
import cn.bugstack.types.common.Constants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.redisson.api.RMap;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class PracticeStrategyIntegrationTest {

    private static final long STRATEGY_ID = 100001L;

    @Resource private DataSource dataSource;
    @Resource private IStrategyArmory armory;
    @Resource private IStrategyDispatch dispatch;
    @Resource private IRedisService redis;

    @Test
    public void assemblesFourIsolatedPoolsAndDrawsOnlyConfiguredAwards() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertEquals("big_market_practice", connection.getCatalog());
        }

        assertTrue(armory.assembleLotteryStrategy(STRATEGY_ID));

        assertPool(null, ids(101, 102, 103, 104, 105, 106, 107, 108, 109));
        assertPool("4000:102,103,104,105", ids(102, 103, 104, 105));
        assertPool("5000:102,103,104,105,106,107", ids(102, 103, 104, 105, 106, 107));
        assertPool("6000:102,103,104,105,106,107,108,109", ids(102, 103, 104, 105, 106, 107, 108, 109));
    }

    private void assertPool(String rule, Set<Integer> allowed) {
        String poolKey = String.valueOf(STRATEGY_ID) + (rule == null ? "" : "_" + rule);
        String tableKey = Constants.RedisKey.STRATEGY_RATE_TABLE_KEY + poolKey;
        String rangeKey = Constants.RedisKey.STRATEGY_RATE_RANGE_KEY + poolKey;
        RMap<Integer, Integer> table = redis.getMap(tableKey);
        Integer range = redis.getValue(rangeKey);
        assertNotNull("Missing Redis range: " + rangeKey, range);
        assertTrue("Empty pool: " + poolKey, range > 0);
        assertEquals("Table and range differ: " + poolKey, range.intValue(), table.size());
        assertFalse("Empty Redis table: " + poolKey, table.isEmpty());
        assertEquals("Incorrect award set: " + poolKey, allowed, new HashSet<>(table.values()));
        for (int i = 0; i < 20; i++) {
            Integer awardId = rule == null ? dispatch.getRandomAwardId(STRATEGY_ID)
                    : dispatch.getRandomAwardId(STRATEGY_ID, rule);
            assertTrue("Unexpected draw " + awardId + " in " + poolKey, allowed.contains(awardId));
        }
    }

    private static Set<Integer> ids(Integer... values) {
        return new HashSet<>(Arrays.asList(values));
    }
}
