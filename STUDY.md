# 大营销项目：持续练习仓库

本目录用于按教程持续开发。初始版本来自本地教程仓库的分支
`231231-xfg-strategy-armory-rule-weight`，固定提交
`33e7936aeb66861e73efddf79caa9e5c9c03f9fa`。
原始抽奖业务实现和教程 SQL 保留，练习库配置、Redis 前缀与测试在此基础上单独修改。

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

在项目根目录用 Maven 编译后，可通过 IDEA 运行启动类
`big-market-app/src/main/java/cn/bugstack/Application.java`。运行
`StrategyTest` 需要相应数据库样例数据和 Redis 服务。

## 练习数据库与测试

- MySQL `127.0.0.1:13306`，库名 `big_market_practice`。已从本节 SQL
  导入四张表；练习配置在 `big-market-app/src/main/resources/application-dev.yml`。
- Redis `127.0.0.1:16379` 与其他项目共享服务，但本项目使用
  `big_market_practice_` 缓存键前缀，避免和原项目的奖池冲突。
- 可重复导入的练习脚本：`docs/dev-ops/environment/mysql/sql/big_market_practice.sql`。
  原始教程 SQL 仍以 `big_market` 为目标，切勿用它初始化练习库。
- `PracticeStrategyIntegrationTest` 检查数据库名、四个 Redis 奖池的装配表、
  4000/5000/6000 档奖品范围以及实际抽奖结果。已在本机 JDK 17 上通过。

本机 IDEA 的 Project SDK、Maven importer/runner 和该测试的 JRE 都选
`D:\partship\ZhongZhou\SoftWare\jdk17`。
当前项目使用 Lombok 1.18.26，拿 JDK 21 编译会出现 `JCImport.qualid` 错误。
项目编译目标仍是 Java 8；JDK 17 是当前环境中已经验证可运行的编译器。

本机 Maven 全局配置的 Aliyun 镜像与已缓存依赖的 `central` 仓库标识不一致；
可在本项目根目录用 `maven-settings.xml` 避开这个镜像并编译包括测试在内的源码：

```powershell
mvn -o -gs .\maven-settings.xml -s .\maven-settings.xml test-compile
```

如要使用 Maven 直接运行测试（非 IDEA 的 JUnit 运行图标），需要先联网下载
Surefire 2.22.2 所需的 `surefire-junit-platform`。本机离线时我通过 Maven 编译
测试源码、再由 JUnitCore 直接执行上述测试，结果 `OK (1 test)`。
`mvn package` 还需要 Spring Boot 打包插件的 `spring-boot-loader-tools:2.7.12`；
本机离线缓存也缺少这个插件依赖，所以本次未验证可执行 JAR 打包。

## 继续下一节

当前代码是第四节完成后的状态。学习下一节时，先从这个版本创建新的分支，
按教程自己修改并提交；需要回看第四节起点时，再与本目录的基线提交比较。

## 当前进度：抽奖前置规则过滤

对应教程分支 `240106-xfg-raffle-rule-before`，原始提交 `49e0472ac3bb607440d398f2fe764869ab92b91d`。源码按教程合入，练习项目的数据库 `big_market_practice` 和 Redis 前缀继续保持隔离。

建议依次阅读：

1. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/service/raffle/AbstractRaffleStrategy.java`：抽奖总流程。
2. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/service/raffle/DefaultRaffleStrategy.java`：黑名单优先及规则遍历。
3. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/service/rule/factory/DefaultLogicFactory.java`：过滤器映射。
4. `big-market-domain/src/main/java/cn/bugstack/domain/strategy/service/rule/impl/`：黑名单与权重规则。
5. `big-market-app/src/test/java/cn/bugstack/test/domain/RaffleStrategyTest.java`：本节两个演示测试。

练习库新增奖品 ID `100`，并将 `rule_blacklist` 设置为 `100:user001,user002,user003`；可重建练习库的 SQL 快照已同步更新。JDK 17 下源码编译通过；先运行 `PracticeStrategyIntegrationTest` 装配奖池，再运行 `RaffleStrategyTest`，共通过 3 个测试。教程代码目前把用户积分临时写在 `RuleWeightLogicFilter.userScore`，并按升序选第一个满足门槛的值；这意味着高于 5000 分仍可能落到 4000 档，学习时请注意。