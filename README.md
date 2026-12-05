# 老吴学 · LaoWu Studies

Minecraft 1.20.1 / Forge 47.4.20 / Java 17。Mod ID 为 `laowu_studies`。项目目录名为 `LaoWu Studies-1.20.1-forge`。

老吴学把猫咪梗带进 Minecraft。现有内容包括猫咪变种、哈气和缠斗、回血、撼地掌、矿车压扁，以及特殊个体耄耋。

## 已有内容

- 普通猫会哈气、对峙、缠斗和回血，也会使用撼地掌。附近的普通猫会靠近正在移动的矿车，接触后压扁 15 秒，再恢复常态。
- 将猫命名为 `maodie` 可触发耄耋，拥有专属模型、音效和 Boss 血条。
- 0.2.2 加入了丑橘、小鼻噶和大开门。丑橘戴青绿色项圈，小鼻噶是灰白花猫，大开门是戴蓝色护耳帽的三花猫。

现有 Salvend 若启用了猫模块，会与本模组同时注入并渲染原版猫。测试请用单独实例。

Windows 构建命令为 `gradlew.bat build`。客户端测试入口是 `gradlew.bat runClient`，专用服务端入口是 `gradlew.bat runServer`。

## 猫咪变种

丑橘、小鼻噶和大开门各有 3% 的概率出现在自然生成的猫里。豹猫喂鱼首次取得信任时也判定一次，抽中就变成归喂鱼玩家所有的家猫。给现有猫使用命名牌，写入「丑橘」「小鼻噶」或「大开门」即可直接换成对应外观，变种会随猫存档。

## 后续计划

后续版本可能加入更多梗猫咪，为它们制作贴图、模型或有辨识度的配饰。具体名单以实际发布为准。

## 上游与许可

老吴学是面向 Minecraft 1.20.1 Forge 的《吴家物语》部分功能移植，基于 FunctionHookTJU（宇佐见函钩）的[《吴家物语》1.8.1](https://github.com/FunctionHookTJU/old_wu_java-template-26.2/releases/tag/1.8.1)。上游代码采用 CC0-1.0，老吴学新增的 Forge 移植代码采用 MIT。来自上游的猫音效及耄耋贴图归上游权利方所有。另行使用这些素材请联系上游作者。上游许可全文与素材来源见 [LICENSE-UPSTREAM-CC0.txt](LICENSE-UPSTREAM-CC0.txt)、[LICENSE](LICENSE) 和 [UPSTREAM.md](UPSTREAM.md)。
