# 大营销项目：第四节练习起点

本目录是独立的练习副本，来自本地教程仓库的分支
`231231-xfg-strategy-armory-rule-weight`，固定提交
`33e7936aeb66861e73efddf79caa9e5c9c03f9fa`。
源码和数据库脚本保持该分支原样；本文只是练习说明。

## 从哪里看起

1. 根目录 `pom.xml`：五个模块的 Maven 聚合。
2. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/service/armory/StrategyArmoryDispatch.java`：普通奖池与权重奖池装配、抽奖入口。
3. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/model/entity/StrategyRuleEntity.java`：解析 `rule_weight` 的规则值。
4. `big-market-infrastructure/src/main/java/cn/bugstack/infrastructure/persistent/repository/StrategyRepository.java`：数据库查询与 Redis 存取。
5. `big-market-app/src/test/java/cn/bugstack/test/domain/StrategyTest.java`：普通抽奖及 4000、5000、6000 档测试。
6. `docs/dev-ops/environment/mysql/sql/big_market.sql`：本节的示例表结构与数据。

## 本地运行

用 IDEA 打开**本目录的根 `pom.xml`**，等待 Maven 导入；在
`big-market-app/src/main/resources/application-dev.yml` 中核对 MySQL、Redis
连接设置。若要导入教程 SQL，先使用单独的练习数据库并核对脚本，避免覆盖已有项目的数据。

在项目根目录运行 `mvn -DskipTests package` 可构建模块；启动类位于
`big-market-app/src/main/java/cn/bugstack/Application.java`。运行
`StrategyTest` 需要相应数据库样例数据和 Redis 服务。

本次环境里执行 `mvn -o -DskipTests package` 时，`types`、`domain`、
`trigger` 编译通过；构建在 `infrastructure` 处停止，因为本机 Maven 缓存缺少
`org.redisson:redisson-spring-boot-starter:3.23.4`，离线模式不能下载。
网络可用的本机上正常导入 Maven 依赖后再构建即可；目前尚未验证运行时测试。

## 继续下一节

当前代码是第四节完成后的状态。学习下一节时，先从这个版本创建新的分支，
按教程自己修改并提交；需要回看第四节起点时，再与本目录的基线提交比较。
