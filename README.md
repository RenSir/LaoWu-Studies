# 老吴学 · LaoWu Studies

Minecraft 1.20.1 / Forge 47.4.20 / Java 17。Mod ID 为 `laowu_studies`。项目目录名为 `LaoWu Studies-1.20.1-forge`。

移植猫的哈气、对峙、缠斗、回血和撼地掌，以及命名为 `maodie` 触发的耄耋、Boss 血条、模型切换和音效。自动吸附会让附近的普通猫寻路靠近正在移动的矿车，接触后压扁 15 秒，再恢复常态。

现有 Salvend 若启用了猫模块，会与本模组同时注入并渲染原版猫。测试请用单独实例。

Windows 构建命令为 `gradlew.bat build`。客户端测试入口是 `gradlew.bat runClient`，专用服务端入口是 `gradlew.bat runServer`。

## 上游与许可

老吴学是面向 Minecraft 1.20.1 Forge 的《吴家物语》部分功能移植，基于 FunctionHookTJU（宇佐见函钩）的[《吴家物语》1.8.1](https://github.com/FunctionHookTJU/old_wu_java-template-26.2/releases/tag/1.8.1)。上游代码采用 CC0-1.0，老吴学新增的 Forge 移植代码采用 MIT。猫音效和贴图归上游权利方所有。另行使用请联系上游作者。上游许可全文与素材来源见 [LICENSE-UPSTREAM-CC0.txt](LICENSE-UPSTREAM-CC0.txt)、[LICENSE](LICENSE) 和 [UPSTREAM.md](UPSTREAM.md)。
