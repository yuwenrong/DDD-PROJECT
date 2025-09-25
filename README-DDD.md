# DDD项目结构说明

本项目展示了如何使用领域驱动设计(DDD)原则构建Spring Boot应用程序。以下是项目的核心结构和模块说明。

## 项目结构

```
src/main/java/com/example/ddd/
├── domain/                 # 领域层 - 包含核心业务逻辑
│   ├── model/              # 领域模型（实体、值对象、聚合根）
│   ├── repository/         # 仓储接口
│   └── service/            # 领域服务
├── application/            # 应用层 - 协调领域对象完成用例
│   └── service/            # 应用服务
├── infrastructure/         # 基础设施层 - 提供技术实现
│   └── repository/         # 仓储实现
├── interface/              # 表示层 - 用户界面和API
│   └── controller/         # REST控制器
└── config/                 # 配置类
```

## 模块说明

### 1. 领域层 (Domain Layer)

**领域层是DDD的核心**，包含了业务的核心概念、规则和逻辑。

#### 领域模型 (domain.model)
- **Order.java**: 订单实体，作为聚合根
- **OrderItem.java**: 订单项，作为值对象（不可变）
- **OrderStatus.java**: 订单状态枚举

#### 仓储接口 (domain.repository)
- **OrderRepository.java**: 定义订单的持久化操作接口

#### 领域服务 (domain.service)
- **OrderDomainService.java**: 包含不属于特定实体的业务逻辑

### 2. 应用层 (Application Layer)

应用层协调领域对象完成系统用例，不包含业务规则。

- **OrderApplicationService.java**: 订单应用服务接口
- **impl.OrderApplicationServiceImpl.java**: 订单应用服务实现

### 3. 基础设施层 (Infrastructure Layer)

基础设施层提供技术实现，支持其他层的功能。

- **repository.OrderRepositoryImpl.java**: 订单仓储的内存实现（示例）

### 4. 表示层 (Interface Layer)

表示层负责与用户交互，处理HTTP请求和响应。

- **controller.OrderController.java**: REST API控制器

### 5. 配置 (Config)

- **ApplicationConfig.java**: Spring配置类，定义Bean

## DDD核心概念说明

### 实体 (Entity)
- 由唯一标识定义，具有生命周期和可变状态
- 示例：Order类

### 值对象 (Value Object)
- 由其属性值定义，不可变，无标识
- 示例：OrderItem类

### 聚合根 (Aggregate Root)
- 实体的一种，作为聚合的入口点，维护聚合的完整性
- 示例：Order类（作为订单聚合的根）

### 领域服务 (Domain Service)
- 封装不属于特定实体或值对象的业务逻辑
- 示例：OrderDomainService类

### 仓储 (Repository)
- 提供对聚合根的持久化和检索操作
- 示例：OrderRepository接口和OrderRepositoryImpl实现

### 应用服务 (Application Service)
- 协调领域对象完成用例，处理事务和安全
- 示例：OrderApplicationService接口和实现

### 分布式锁 (Distributed Lock)
分布式锁用于在分布式环境中保护共享资源，防止并发操作导致的数据不一致问题。本项目使用Redisson实现分布式锁，已集成到关键业务流程中。

#### 依赖配置
```xml
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson-spring-boot-starter</artifactId>
    <version>3.32.0</version>
</dependency>
```

#### 配置方式
通过application.properties配置Redis连接信息：
```properties
# Redis配置 - 用于分布式锁
spring.data.redis.host=localhost
spring.data.redis.port=6379
```

#### 核心组件

1. **DistributedLockManager** - 基础设施层的分布式锁管理器
   ```java
   @Component
   public class DistributedLockManager {
       private final RedissonClient redissonClient;
       
       // 提供各种锁操作方法
       public boolean lock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
           // 实现加锁逻辑
       }
       
       public void unlock(String lockKey) {
           // 实现释放锁逻辑
       }
   }
   ```

2. **OrderLockService** - 领域服务，提供订单相关的锁操作
   ```java
   @Service
   public class OrderLockService {
       private final DistributedLockManager distributedLockManager;
       
       // 提供订单支付、取消等操作的锁
       public boolean tryLockOrderPayment(String orderId) {
           // 实现获取订单支付锁
       }
       
       public <T> T executeWithOrderLock(String orderId, LockCallback<T> action) {
           // 执行加锁的订单操作
       }
   }

## 如何运行项目

1. 确保已安装JDK 17和Maven
2. 运行 `mvn spring-boot:run` 启动应用
3. 使用REST API与应用交互

## API端点

- POST /api/orders - 创建订单
- POST /api/orders/{orderId}/items - 添加订单项
- POST /api/orders/{orderId}/submit - 提交订单
- POST /api/orders/{orderId}/pay - 支付订单
- POST /api/orders/{orderId}/cancel - 取消订单
- GET /api/orders/{orderId} - 查询订单

## 注意事项

- 本示例使用内存存储，实际应用中应替换为数据库存储
- 为了简化，没有包含完整的异常处理和参数验证
- 项目结构可以根据实际业务需求进行调整和扩展