# wxcloudrun-springboot
[![GitHub license](https://img.shields.io/github/license/WeixinCloud/wxcloudrun-express)](https://github.com/WeixinCloud/wxcloudrun-express)
![GitHub package.json dependency version (prod)](https://img.shields.io/badge/maven-3.6.0-green)
![GitHub package.json dependency version (prod)](https://img.shields.io/badge/jdk-11-green)

微信云托管 Java Springboot 框架模版，实现简单的计数器读写接口，使用云托管 MySQL 读写、记录计数值。

![](https://qcloudimg.tencent-cloud.cn/raw/be22992d297d1b9a1a5365e606276781.png)


## 快速开始
前往 [微信云托管快速开始页面](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/basic/guide.html)，选择相应语言的模板，根据引导完成部署。

## 本地调试
下载代码在本地调试，请参考[微信云托管本地调试指南](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/guide/debug/)。

## 实时开发
代码变动时，不需要重新构建和启动容器，即可查看变动后的效果。请参考[微信云托管实时开发指南](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/guide/debug/dev.html)

## Dockerfile最佳实践
请参考[如何提高项目构建效率](https://developers.weixin.qq.com/miniprogram/dev/wxcloudrun/src/scene/build/speed.html)

## 目录结构说明
~~~
.
├── Dockerfile                      Dockerfile 文件
├── LICENSE                         LICENSE 文件
├── README.md                       README 文件
├── container.config.json           模板部署「服务设置」初始化配置（二开请忽略）
├── mvnw                            mvnw 文件，处理mevan版本兼容问题
├── mvnw.cmd                        mvnw.cmd 文件，处理mevan版本兼容问题
├── pom.xml                         pom.xml文件
├── settings.xml                    maven 配置文件
├── springboot-cloudbaserun.iml     项目配置文件
└── src                             源码目录
    └── main                        源码主目录
        ├── java                    业务逻辑目录
        └── resources               资源文件目录
~~~


## 出摊赚了吗服务 API 文档

本服务用于承载「出摊赚了吗」的云托管后端能力：

- 出摊记录新增、查询、详情、删除、清空
- 最近记录和月度汇总
- 摊主资料与常用固定成本设置
- 四类经营计算的服务端复算

用户隔离：

- 微信云托管会在请求头中注入 `x-wx-openid`。
- 本服务用 `x-wx-openid` 作为 `owner_openid`，隔离每个用户的数据。
- 本地调试没有该请求头时，会使用 `local-dev-openid`。

### `GET /api/health`

健康检查。

```json
{
  "code": 0,
  "data": {
    "status": "ok",
    "openid": "local-dev-openid",
    "time": "2026-07-02T09:00:00"
  }
}
```

### `POST /api/calculate`

只计算，不保存。

```json
{
  "type": "daily",
  "input": {
    "revenue": 980,
    "boothFee": 120,
    "purchaseCost": 380,
    "packagingCost": 40,
    "transportCost": 30
  }
}
```

### `POST /api/records`

保存一条记录。服务端会按 `type` 重新计算 `result`。

```json
{
  "type": "daily",
  "title": "东门夜市",
  "date": "2026-07-02",
  "input": {
    "date": "2026-07-02",
    "stallName": "东门夜市",
    "revenue": 980,
    "boothFee": 120,
    "purchaseCost": 380
  }
}
```

支持类型：

- `daily`
- `breakeven`
- `product`
- `clearance`

### `GET /api/records`

查询记录列表。

参数：

- `type`：可选，默认 `all`
- `page`：可选，默认 `1`
- `pageSize`：可选，默认 `50`

### `GET /api/records/recent`

查询最近记录。

参数：

- `limit`：可选，默认 `3`

### `GET /api/records/monthly-summary`

查询月度日结汇总。

参数：

- `month`：可选，格式 `YYYY-MM`

### `GET /api/records/{id}`

查询记录详情。

### `DELETE /api/records/{id}`

删除单条记录。

### `DELETE /api/records`

清空当前用户的全部出摊记录。

### `GET /api/settings`

读取摊主资料与默认成本设置。

### `PUT /api/settings`

保存摊主资料与默认成本设置。

```json
{
  "settings": {
    "profile": {
      "ownerName": "阿星",
      "stallName": "阿星柠檬茶",
      "businessType": "饮品",
      "mainLocation": "东门夜市",
      "phone": ""
    },
    "fixedCosts": {
      "boothFee": "120",
      "transportCost": "30",
      "laborCost": "",
      "utilityCost": "",
      "equipmentCost": "",
      "otherFixedCost": "",
      "packageCost": "1",
      "lossRate": "5"
    }
  }
}
```

## 模板计数器 API

### `GET /api/count`

获取当前计数

#### 请求参数

无

#### 响应结果

- `code`：错误码
- `data`：当前计数值

##### 响应结果示例

```json
{
  "code": 0,
  "data": 42
}
```

#### 调用示例

```
curl https://<云托管服务域名>/api/count
```



### `POST /api/count`

更新计数，自增或者清零

#### 请求参数

- `action`：`string` 类型，枚举值
  - 等于 `"inc"` 时，表示计数加一
  - 等于 `"clear"` 时，表示计数重置（清零）

##### 请求参数示例

```
{
  "action": "inc"
}
```

#### 响应结果

- `code`：错误码
- `data`：当前计数值

##### 响应结果示例

```json
{
  "code": 0,
  "data": 42
}
```

#### 调用示例

```
curl -X POST -H 'content-type: application/json' -d '{"action": "inc"}' https://<云托管服务域名>/api/count
```

## 使用注意
如果不是通过微信云托管控制台部署模板代码，而是自行复制/下载模板代码后，手动新建一个服务并部署，需要在「服务设置」中补全以下环境变量，才可正常使用，否则会引发无法连接数据库，进而导致部署失败。
- MYSQL_ADDRESS
- MYSQL_PASSWORD
- MYSQL_USERNAME
以上三个变量的值请按实际情况填写。如果使用云托管内MySQL，可以在控制台MySQL页面获取相关信息。


## License

[MIT](./LICENSE)
