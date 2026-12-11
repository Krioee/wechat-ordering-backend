# 微信点餐小程序后端

微信点餐小程序的后端，Spring Boot 2.7.18 + MyBatis-Plus，后端由我独立完成。

5 个 Controller，20 个接口，6 张表。链路是：微信登录（code2session 换 openid 自动注册）→ 开台关台 → 菜品增删改和上下架 → 下单、查单、结账、取消 → 服务员订单列表。

## 技术栈

- Spring Boot 2.7.18、Java 8、MyBatis-Plus 3.5.5、MySQL 5.7+
- Druid 1.2.20、JWT（jjwt 0.11.5）、SpringDoc（OpenAPI 3，Swagger UI）
- Hutool 5.8.25、Lombok

## 表结构

`users` / `category` / `dish` / `restaurant_table` / `orders` / `order_item`，建表脚本在 `db/schema.sql`。

两个状态位：

- `orders.status`：0 待支付，1 已支付，2 已取消
- `restaurant_table.status`：0 空闲，1 占用未下单，2 占用已下单

下完单会把餐桌从 1 推到 2，这样同一张桌子不会重复下单。

## 下单链路

下单接口用 `@Transactional(rollbackFor = Exception.class)` 把四步串成一次事务：

1. 校验菜品存在且在售、餐桌状态为 1
2. 服务端按菜品现价用 `BigDecimal` 重算金额，不采信客户端传来的价格
3. 写 `orders` 和 `order_item`
4. 把餐桌状态改成 2

任一步失败整体回滚，防止客户端改价和脏数据落库。

## 怎么跑

1. 建库导表：`mysql -uroot -p < db/schema.sql`
2. 把 `src/main/resources/application-example.yml` 复制成同目录的 `application.yml`，填数据库口令、小程序 appid/secret、JWT 密钥、上传目录
3. `mvn spring-boot:run`，默认 8080
4. Swagger UI 在 `http://localhost:8080/swagger-ui.html`，仓库里的 `SpringBootWechatLogin-api.yaml` 是导出的 OpenAPI 文件

JDK 用 8 到 21。23 以后默认关掉注解处理，Lombok 的 getter/setter 不生成，会报一堆找不到符号，换 17 最省事。

## 边界

- 小程序前端不是我写的，这里只有后端
- 没有缓存和消息队列，也没做过并发压测。同一张桌子的重复下单靠餐桌状态位判断，不是数据库锁
- 微信登录要真实的 appid/secret 才能走通，没有的话其余接口可以先用测试数据

建表脚本是按实体类整理的，字段类型和索引跟当年开发用的库可能有细微差异。
