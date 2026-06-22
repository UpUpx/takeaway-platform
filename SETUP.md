# 环境配置指南

## 需要安装的软件

### 1. 安装Java 17
下载地址：https://www.oracle.com/java/technologies/downloads/#java17
或使用OpenJDK：https://adoptium.net/

安装后配置环境变量：
- JAVA_HOME: Java安装目录
- Path中添加: %JAVA_HOME%\bin

验证安装：
```bash
java -version
```

### 2. 安装Maven
下载地址：https://maven.apache.org/download.cgi

解压后配置环境变量：
- MAVEN_HOME: Maven解压目录
- Path中添加: %MAVEN_HOME%\bin

验证安装：
```bash
mvn -version
```

## 运行项目

### 后端
```bash
cd E:\ProjectFolderForClaude\RuoYi\takeaway-platform
mvn spring-boot:run
```

### 前端
```bash
cd frontend
npm install
npm run dev
```

## 使用IntelliJ IDEA（最简单）

1. 打开IDEA，选择 Open 打开项目目录
2. IDEA会自动识别Maven项目
3. 等待依赖下载完成
4. 右键 TakeawayApplication.java -> Run
