---
name: Login System Implementation Plan
description: 登录系统实现计划
type: plan
created: 2026-04-17
branch: 001-login-system
spec: specs/001-login-system.md
status: ready
---

# 登录系统实现计划

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.5 | 后端框架 |
| MyBatis-Plus | 3.5.3.1 | ORM框架 |
| MySQL | - | 数据库 |
| Redis | - | 验证码缓存、登录失败计数 |
| Hutool | 5.8.20 | 工具库 |
| Lombok | - | 简化代码 |

---

## 实现步骤

### Phase 1: 数据层 (Data Layer)

#### 1.1 数据库表创建
- 创建 `user` 用户表
- 创建 `verification_code` 验证码表

#### 1.2 实体类 (PO)
- `User.java` - 用户实体
- `VerificationCode.java` - 验证码实体

#### 1.3 Mapper接口
- `UserMapper.java`
- `VerificationCodeMapper.java`

---

### Phase 2: 服务层 (Service Layer)

#### 2.1 DTO类
- `LoginDTO.java` - 登录请求
- `RegisterDTO.java` - 注册请求
- `ResetPasswordDTO.java` - 重置密码请求
- `SmsCodeDTO.java` - 发送验证码请求
- `UserVO.java` - 用户返回信息

#### 2.2 Service接口与实现
- `AuthService.java` - 认证服务接口
- `AuthServiceImpl.java` - 认证服务实现
- `SmsService.java` - 短信服务接口
- `SmsServiceImpl.java` - 短信服务实现（模拟）

---

### Phase 3: 控制层 (Controller Layer)

#### 3.1 Controller
- `AuthController.java` - 认证控制器

#### 3.2 统一响应
- `Result.java` - 统一响应类

---

### Phase 4: 安全与配置 (Security & Config)

#### 4.1 工具类
- `PasswordUtil.java` - 密码加密工具（BCrypt）
- `JwtUtil.java` - JWT Token工具
- `PhoneValidator.java` - 手机号验证工具

#### 4.2 Redis配置
- 验证码存储
- 登录失败计数

#### 4.3 拦截器/过滤器
- `AuthInterceptor.java` - 登录拦截器

---

### Phase 5: 配置文件

#### 5.1 application.yml
- 数据库配置
- Redis配置
- JWT配置

---

## 文件结构

```
src/main/java/com/example/demo/
├── config/
│   ├── RedisConfig.java
│   └── WebConfig.java
├── controller/
│   └── AuthController.java
├── dao/
│   ├── UserMapper.java
│   └── VerificationCodeMapper.java
├── dto/
│   ├── LoginDTO.java
│   ├── RegisterDTO.java
│   ├── ResetPasswordDTO.java
│   └── SmsCodeDTO.java
├── interceptor/
│   └── AuthInterceptor.java
├── po/
│   ├── User.java
│   └── VerificationCode.java
├── service/
│   ├── AuthService.java
│   ├── SmsService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       └── SmsServiceImpl.java
├── util/
│   ├── JwtUtil.java
│   ├── PasswordUtil.java
│   └── PhoneValidator.java
├── vo/
│   ├── UserVO.java
│   └── Result.java
└── LingmaDemoApplication.java

src/main/resources/
├── application.yml
└── mapper/
    ├── UserMapper.xml
    └── VerificationCodeMapper.xml
```

---

## 执行顺序

1. ✅ 更新 pom.xml 添加 JWT、BCrypt 依赖
2. ✅ 创建数据库表 SQL
3. ✅ 创建实体类 (PO)
4. ✅ 创建 Mapper
5. ✅ 创建 DTO/VO
6. ✅ 创建工具类
7. ✅ 创建 Service
8. ✅ 创建 Controller
9. ✅ 创建配置类
10. ✅ 更新 application.yml

---

_创建时间: 2026-04-17_