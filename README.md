# TpaOpBlock

禁止 OP 使用 `/tpa`、`/tpahere`，普通玩家的 `/tpa` 权限由 LuckPerms `default` 组提供。

## 配置 (plugins/TpaOpBlock/config.yml)

```yaml
blocked-commands:
  - tpa
  - tpahere
message: "&cOP 不能使用 /tpa，请直接用 /tp"
```

OP 使用被拦截的指令时会被取消并收到提示；`/tpaccept`、`/tpdeny` 不受影响。
