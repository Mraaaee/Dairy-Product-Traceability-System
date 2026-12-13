乳制品溯源系统（Dairy Traceability）
一个基于 Spring Boot、Vue 3、MySQL 与 FISCO BCOS 的乳制品全生命周期溯源原型系统。
业务数据保存在 MySQL，关键溯源动作同步写入区块链合约，覆盖牧场、运输、加工、仓储配送、销售、消费者查询与管理员处置等角色。

本项目当前更接近毕业设计 / 演示原型，代码库中存在明文示例密钥、公开注册可自选角色、部分链上功能未完全接线等情况，不建议未经加固直接用于生产环境。

1. 项目简介
系统围绕“一批奶从牧场到消费者”的链路建模：

牧场登记原奶并生成溯源码，记录冷链运输；
加工厂将多个溯源码归入生产批次，上传质检信息；
物流商记录仓储环境、配送与签收信息；
销售商登记货架位置与促销信息；
消费者按溯源码查询全生命周期时间线并提交投诉；
管理员查看用户、处理投诉、处置预警。
后端在写数据库的同时，会把关键节点调用到 Solidity 合约 DairyTraceability 上，形成链上溯源记录。前端通过 /api 代理访问后端，使用 JWT 完成认证与角色鉴权。

2. 角色与功能
角色	主要页面 / 权限	后端接口前缀	说明
farm	奶源登记、运输批次	/api/farm/**	登记原奶检测数据，生成溯源码；记录冷链温度与车辆信息
factory	生产加工、质检报告	/api/factory/**	创建加工批次并关联溯源码，上传质检指标
logistics	仓储环境、配送信息	/api/logistics/**	记录温湿度、签收人与地理信息，并同步到链上
sales	销售关联	/api/sales/**	将批次与货架位置、促销信息关联并上链
consumer	溯源查询、投诉	/api/consumer/**	查询数据库时间线与投诉列表，提交投诉
admin	用户、投诉、预警	/api/admin/**	拥有全部业务权限，可处理投诉与预警
匿名	登录、注册	/api/auth/**	注册、登录；忘记密码页面仅前端演示
注意：admin 拥有全部角色的接口权限；前端路由与后端 SecurityConfig 均按上述角色做了限制。

3. 技术栈
层次	技术 / 版本	来源
后端框架	Spring Boot 2.7.18、Java 11	backend/demo/pom.xml
Web / 安全	Spring Web、Validation、Spring Security	backend/demo/pom.xml
认证	JJWT 0.11.5，HS256，Bearer Token	JwtTokenService、JwtAuthFilter
持久层	Spring Data JPA、Hibernate、MySQL Connector/J	backend/demo/pom.xml
数据库迁移	Flyway 9.22.3（flyway-core + flyway-mysql）	backend/demo/src/main/resources/db/migration/
区块链	FISCO BCOS Java SDK 3.3.0	pom.xml、SdkBeanConfig
智能合约	Solidity ^0.8.0	backend/demo/src/main/contracts/DairyTraceability.sol
前端框架	Vue 3.5、TypeScript 5.9、Vite 7	dairy-trace-web/package.json
前端状态 / 路由	Pinia 3、Vue Router 4	dairy-trace-web/package.json
数据库	MySQL 8（utf8mb4_0900_ai_ci、MySQL8Dialect）	database/schema.mysql.sql、配置
4. 目录结构
g:/毕设/项目/项目/
├── README.md                          # 本说明文档
├── LICENSE                            # MIT License
├── database/
│   └── schema.mysql.sql               # MySQL 8 建库建表基线脚本（16 张表）
├── backend/
│   └── demo/                          # Maven / Spring Boot 后端工程
│       ├── pom.xml
│       ├── src/main/contracts/
│       │   └── DairyTraceability.sol  # Solidity 溯源合约源码
│       ├── src/main/resources/
│       │   ├── application.properties # 服务、数据库、JWT、链配置
│       │   ├── abi/                   # 合约 ABI
│       │   ├── conf/                  # FISCO SDK 证书与私钥
│       │   └── db/migration/          # Flyway V1 ~ V5 迁移脚本
│       ├── src/main/java/org/example/demo/
│       │   ├── api/                   # Controller 与统一异常处理
│       │   ├── business/              # AuthService、TraceService 等业务服务
│       │   ├── blockchain/            # DairyContractService 合约调用封装
│       │   ├── config/                # BCOS、合约、系统配置
│       │   ├── constants/             # ABI 常量
│       │   ├── contracts/             # 生成的合约 Java 包装类
│       │   ├── model/                 # CommonResponse 等响应模型
│       │   ├── persistence/           # JPA 实体与 Repository
│       │   ├── security/              # JWT 过滤器、服务、安全配置
│       │   ├── service/               # SDK 生成的交易处理器封装
│       │   └── util/                  # ID 生成工具
│       └── target/                    # Maven 编译产物，可删除后重新构建
└── dairy-trace-web/                   # Vue 3 + Vite 前端工程
    ├── package.json
    ├── package-lock.json
    ├── vite.config.ts                 # /api 代理到 http://localhost:8080
    ├── index.html
    ├── tsconfig*.json
    ├── src/
    │   ├── main.ts                    # 应用入口
    │   ├── App.vue
    │   ├── style.css                  # 全局样式与亮/暗主题
    │   ├── types.ts
    │   ├── router/                    # 路由与角色守卫
    │   ├── lib/                       # fetch 封装、localStorage 封装
    │   ├── stores/                    # auth / data / theme 三个 Pinia Store
    │   ├── components/
    │   ├── assets/
    │   └── views/                     # 18 个页面视图
    ├── public/
    ├── dist/                          # 前端构建产物，可删除后重新构建
    └── node_modules/                  # npm 依赖目录，不属于源码
backend/demo/target、dairy-trace-web/dist 和 node_modules 均为构建或依赖产物，README 不解读其二进制内容，可直接删除后重新生成。

5. 系统架构
/api 代理
用户
Vue 3 前端 :5173
Spring Boot 后端 :8080
MySQL 8 dairy_trace
FISCO BCOS Java SDK
FISCO BCOS 3 节点
DairyTraceability 合约
JWT 认证与角色鉴权
数据流特点：

业务表是页面列表、时间线和后台管理的主要数据来源；
奶源登记、运输、加工、物流同步、销售关联、投诉提交等动作会调用合约；
消费者溯源接口 GET /api/consumer/trace 当前返回数据库时间线，链上查询方法 TraceService.traceFromChain 已实现但尚未通过 Controller 暴露。
6. 快速开始
6.1 环境要求
依赖	要求
JDK	11
Maven	任意与 JDK 11 兼容的版本
MySQL	8.x，建议使用 utf8mb4_0900_ai_ci
Node.js / npm	Vite 7 建议使用 Node.js 20.19+ 或 22.12+
FISCO BCOS	3.x 节点，group0，且已部署 DairyTraceability 合约
如果只希望启动前端查看演示界面，可以暂时跳过链节点；但涉及链上写入的接口会失败，后端默认启动时会检查链连接。

6.2 初始化数据库
推荐流程：

先执行静态基线脚本：

mysql -u root -p < g:/毕设/项目/项目/database/schema.mysql.sql
该脚本会创建 dairy_trace 数据库和 16 张表。

再启动后端，让 Flyway 接管后续迁移。配置中已启用：

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
对已有数据但无 Flyway 历史记录的库，Flyway 会以基线方式启动并应用后续迁移。

为什么不能直接只用 V1__init.sql？
V5__widen_ref_columns.sql 会修改 trace_queries，但 V1~V5 中没有创建该表的脚本。若从空库仅运行 Flyway，V5 可能失败。因此建议先执行 database/schema.mysql.sql 建立完整基线。
静态 schema 与 Flyway 存在字段宽度和枚举类型差异：静态脚本部分字段为 VARCHAR(64) 或 ENUM，迁移链最终调整为 VARCHAR(78) / VARCHAR。请以 Flyway 迁移结果为准。

6.3 配置后端
编辑：

g:/毕设/项目/项目/backend/demo/src/main/resources/application.properties
至少需要确认：

spring.datasource.url / username / password 指向你的 MySQL；
network.peers[0] 指向你的 FISCO BCOS 节点；
contract.dairyTraceabilityAddress 为已部署合约地址；
app.jwt.secret 改成足够长的随机字符串；
app.cors.allowed-origins 包含前端地址，默认允许 http://localhost:5173 与 http://127.0.0.1:5173。
若本机没有链节点，仅做前端页面联调，可追加：

bcos.connect-check=false
注意：这只会跳过启动时的链连接检查，实际链上写入调用仍会失败。

6.4 启动后端
在 PowerShell 中进入后端目录：

cd g:/毕设/项目/项目/backend/demo
mvn spring-boot:run
或打包后运行：

mvn clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
后端默认监听 http://localhost:8080。

6.5 启动前端
cd g:/毕设/项目/项目/dairy-trace-web
npm install
npm run dev
前端默认使用 Vite 开发服务器，通常是 http://localhost:5173。vite.config.ts 已配置：

server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    },
  },
}
生产构建与预览：

npm run build
npm run preview
6.6 首次登录
当 users 表为空时，后端 AuthService.seedAdmin() 会自动创建演示管理员：

邮箱：admin@demo.com
密码：admin123
首次部署后请立即修改密码，并考虑关闭公开注册或限制可注册角色。

7. 配置说明
配置项	用途	备注
network.peers[0]	FISCO BCOS 节点地址	默认示例为内网地址，需按实际环境修改
cryptoMaterial.certPath	SDK 证书目录	代码默认读取 conf
system.groupId	链群组	默认 group0
system.hexPrivateKey	链账户私钥	敏感值，必须外置并轮换
contract.dairyTraceabilityAddress	合约地址	重新部署合约后必须同步修改
server.port	后端端口	默认 8080
spring.jackson.date-format / time-zone	JSON 时间格式	yyyy-MM-dd HH:mm:ss，GMT+8
spring.datasource.*	MySQL 连接	当前仓库中为示例值，部署前必须替换
spring.jpa.hibernate.ddl-auto	Hibernate DDL 策略	validate，表结构由 schema / Flyway 管理
spring.flyway.*	数据库迁移	启用，位置 classpath:db/migration
app.jwt.secret	JWT 签名密钥	敏感值，生产必须替换
app.jwt.expire-seconds	Token 有效期	默认 86400 秒（24 小时）
app.cors.allowed-origins	允许的前端来源	默认仅本地 5173 端口
bcos.connect-check	是否启动时检查链连接	代码中默认 true，配置未显式声明
仓库中没有 .env 文件，也未读取 System.getenv；配置集中在 application.properties，可通过 Spring Boot 的外部化配置、命令行参数或环境变量覆盖机制进行修改。

8. 后端接口概览
统一响应结构：

{
  "code": "0",
  "message": "",
  "data": {}
}
code 为 "0" 表示成功；前端 apiRequest 会在非 2xx 或 code !== '0' 时抛出错误。受保护接口需要在请求头携带：

Authorization: Bearer <token>
方法	路径	角色	说明
POST	/api/auth/register	匿名	注册，允许传入 role
POST	/api/auth/login	匿名	邮箱或手机号登录，返回 Token
GET	/api/auth/me	已认证	获取当前用户
POST	/api/farm/milk-sources	farm / admin	原奶登记，链上生成溯源码
GET	/api/farm/milk-sources?limit=	farm / admin	原奶列表
POST	/api/farm/transports	farm / admin	运输批次登记
GET	/api/farm/transports?limit=	farm / admin	运输批次列表
POST	/api/factory/processing	factory / admin	加工批次登记并关联溯源码
GET	/api/factory/processing?limit=	factory / admin	加工批次列表
POST	/api/factory/quality	factory / admin	上传质检报告
POST	/api/logistics/warehouse	logistics / admin	仓储环境记录
GET	/api/logistics/warehouse?limit=	logistics / admin	仓储记录列表
POST	/api/logistics/delivery	logistics / admin	配送信息登记
GET	/api/logistics/delivery?limit=	logistics / admin	配送记录列表
POST	/api/sales/link	sales / admin	销售关联登记
GET	/api/sales/link?limit=	sales / admin	销售关联列表
GET	/api/consumer/trace?code=	consumer / admin	查询数据库溯源时间线与投诉
GET	/api/consumer/complaints?ref=	consumer / admin	按溯源码 / 批次号查询投诉
POST	/api/consumer/complaints	consumer / admin	提交投诉
GET	/api/admin/users?limit=	admin	用户列表
GET	/api/admin/complaints?limit=	admin	投诉列表
POST	/api/admin/complaints/{id}/status	admin	更新投诉状态（仅数据库）
GET	/api/admin/alerts?limit=	admin	预警列表
POST	/api/admin/alerts/{id}/resolve	admin	标记预警已解决（仅数据库）
安全配置要点：无状态 Session、关闭 CSRF、JWT 过滤器置于 UsernamePasswordAuthenticationFilter 之前；CORS 允许 GET/POST/PUT/PATCH/DELETE/OPTIONS 及 Authorization、Content-Type 请求头。

9. 数据模型
database/schema.mysql.sql 共定义 16 张表，按业务域分组如下：

业务域	表	主要字段 / 说明
账号与企业	enterprises、users、sessions	企业信息、用户邮箱/手机/角色、会话记录
牧场与原奶	milk_source_records、transport_batches	trace_code 为唯一溯源码；冷链温度、车辆信息
加工与质检	processing_batches、processing_batch_sources、quality_reports	批次号、添加剂、微生物/营养指标；溯源码与批次多对多关联
仓储 / 配送 / 销售	warehouse_records、delivery_updates、sales_links	通过 batch_no 关联加工批次
投诉与预警	complaints、complaint_status_logs、alerts	投诉状态流转记录；原奶不合格、运输温度异常、仓储环境异常
查询与统计	trace_queries、dashboard_metrics_daily	溯源查询记录与每日指标汇总
核心关系：

users.enterprise_id → enterprises.id
sessions.user_id → users.id
milk_source_records.trace_code 是唯一键，被运输表和加工关联表引用
processing_batch_sources 连接 processing_batches.id 与 milk_source_records.trace_code
warehouse_records、delivery_updates、sales_links 通过 batch_no 引用 processing_batches.batch_no
投诉状态日志和预警记录可关联至用户
Flyway 迁移脚本：

脚本	作用
V1__init.sql	初始化主要业务表；状态/角色字段使用 VARCHAR
V2__fix_enum_columns.sql	将枚举风格字段统一为 VARCHAR
V3__add_processing_batch_sources.sql	创建加工批次与溯源码关联表
V4__widen_trace_code.sql	将 trace_code 扩至 VARCHAR(78) 并重建外键
V5__widen_ref_columns.sql	将投诉、预警、查询记录中的引用字段扩至 VARCHAR(78)
10. 区块链与合约
10.1 合约资产
文件	说明
backend/demo/src/main/contracts/DairyTraceability.sol	Solidity 合约源码
backend/demo/src/main/resources/abi/DairyTraceability.abi	合约 ABI
backend/demo/src/main/java/org/example/demo/contracts/DairyTraceability.java	生成的 Java 包装类
backend/demo/src/main/resources/conf/ca.crt、sdk.crt、sdk.key	FISCO SDK 证书与密钥
合约定义的主要业务函数：

registerMilkSource(cowId, testData, qualityPass)：生成 traceId，写入牧场阶段数据；
recordTransport(traceId, temp, vehicleInfo)：写入冷链运输数据，温度异常时发出事件；
recordProcessing(traceId, additives, batchNumber, microbes, nutrition)：写入加工数据，原奶不合格会阻止加工；
updateLogistics(traceId, warehouseTemp, humidity, receiver, geo)：写入仓储与配送数据；
addRetailInfo(traceId, shelf, promo)：写入销售数据；
getProductTrace(traceId)：查询链上完整溯源数据；
fileComplaint(traceId, content)：提交链上投诉；
updateComplaintStatus(traceId, complaintId, status)：管理员更新投诉状态；
setRole(user, role, status)：管理员设置链上角色。
合约事件包括 MilkSourceRegistered、TransportRecorded、ProcessingCompleted、LogisticsUpdated、RetailInfoAdded、ComplaintFiled、ComplaintStatusChanged、TemperatureAlarm。

10.2 后端调用边界
DairyContractService 已封装：

registerMilkSource
recordTransport
recordProcessing
updateLogistics
addRetailInfo
getProductTrace
fileComplaint
parseTraceId
实际调用情况：

业务动作	数据库	链上
原奶登记	写入 milk_source_records	registerMilkSource 返回的 traceId 作为 trace_code
运输登记	写入 transport_batches	recordTransport
加工批次	写入批次与关联表	对每个溯源码调用 recordProcessing
质检报告	更新批次并写入报告	对关联溯源码再次调用 recordProcessing
仓储 / 配送	写入数据库	控制器随后调用 syncLogisticsToChainForBatch → updateLogistics
销售关联	写入 sales_links	syncSalesToChainForBatch → addRetailInfo
投诉提交	写入 complaints	尝试 fileComplaint，失败被静默忽略
投诉状态更新	写入数据库并记日志	合约函数存在，但后端封装与控制器未接线
消费者溯源查询	返回数据库时间线	traceFromChain 已实现，但未暴露为 HTTP 接口
链上角色管理	不涉及数据库	合约有 setRole，后端未封装
更换链或重新部署合约时，需要同步更新 contract.dairyTraceabilityAddress、ABI 文件和生成的 Java 包装类。

11. 前端说明
11.1 入口与路由
前端入口为 dairy-trace-web/src/main.ts，依次初始化主题、Pinia、路由、认证状态，最后挂载应用。

主要路由：

路径	页面	角色
/login、/register、/forgot、/forbidden	登录、注册、忘记密码、无权限	公开
/dashboard	仪表盘	已登录
/farm/milk-source、/farm/transport	奶源、运输	farm / admin
/factory/processing、/factory/quality	加工、质检	factory / admin
/logistics/warehouse、/logistics/delivery	仓储、配送	logistics / admin
/sales/link	销售关联	sales / admin
/consumer/trace、/consumer/complaint	溯源、投诉	consumer / admin
/admin/users、/admin/complaints、/admin/alerts	用户、投诉、预警	admin
路由守卫会在进入页面前调用 auth.hydrate()：未登录跳转登录页，角色不符跳转 /forbidden。

11.2 状态与请求
src/stores/auth.ts：管理 Token、当前用户、登录、注册、登出与 /api/auth/me；
src/stores/data.ts：集中封装所有业务接口调用；
src/stores/theme.ts：明暗主题，保存在 localStorage；
src/lib/api.ts：基于 fetch 的统一请求函数，自动附加 Authorization: Bearer <token>；
Token 保存键为 dairy_trace_token，主题键为 dairy_trace_theme；
请求路径以 /api/... 形式直接传入，由 Vite 开发服务器代理到后端。
/forgot 页面目前仅校验邮箱并提示已发送重置链接，没有调用后端重置密码接口。
DashboardView.vue 中仍保留“数据仅保存在浏览器本地（演示用）”文案，但实际业务数据通过 data.ts 调用后端 API。

12. 测试与部署现状
后端已引入 spring-boot-starter-test，但仓库中未发现测试源码，mvn test 目前没有可执行的单元测试；
前端未发现 *.test.* 或 *.spec.* 测试文件；
未发现 Dockerfile、docker-compose、.sh、.ps1、.bat、Jenkinsfile 等部署脚本；
未发现 .env 文件，也未发现前端 VITE_* 环境变量；
mvn test 可用于验证构建链路，但不能作为功能覆盖依据。
13. 已知限制与安全注意事项
敏感信息明文存放：application.properties 中包含数据库密码、链账户私钥、JWT secret，src/main/resources/conf/sdk.key 也是私钥文件。部署前必须外置到密钥管理服务或环境变量，并轮换已有值。
默认管理员弱口令：首次启动会自动创建 admin@demo.com / admin123，务必立即修改。
公开注册可自选角色：/api/auth/register 允许调用方传入 role，包括 admin，且 /api/auth/** 匿名可访问。非正式环境应增加审批、邀请码或关闭注册。
数据库与链一致性风险：多数业务在数据库事务中同步调用链合约，链失败可能导致数据库回滚；但投诉上链异常被静默忽略，可能造成两边状态不一致。
管理员状态处置未完全上链：合约提供 updateComplaintStatus，但当前控制器只更新数据库。
静态 schema 与 Flyway 差异：请按本文“初始化数据库”章节操作，避免 V5 因缺少 trace_queries 表而失败。
链上查询未暴露：getProductTrace / traceFromChain 已实现，但消费者页面当前展示的是数据库时间线。
合约权限依赖链账户角色：合约使用 onlyRancher / onlyFactory 等修饰符，需由管理员通过 setRole 为链账户授权，否则对应链上写入会失败。
生产网络配置：当前 CORS 仅允许本地 5173 端口，数据库连接使用 useSSL=false。生产环境应收紧来源、启用 HTTPS 与数据库 SSL。
项目定位：这是毕设原型，不应视为已完成审计的生产级溯源平台。
14. 许可证
本项目使用 MIT License，Copyright (c) 2026 Mraaaee。
15.前端页面
注册页面
<img width="1092" height="627" alt="image" src="https://github.com/user-attachments/assets/2914a3f4-afa6-4369-bf81-b3d78ba14c7a" />
管理员界面
<img width="1092" height="627" alt="image" src="https://github.com/user-attachments/assets/e0c32ac4-bf1a-44ef-994f-57d1ad74d5c9" />
16.说明
该项目为本人毕业设计作品，算半个AIcoding作品。
