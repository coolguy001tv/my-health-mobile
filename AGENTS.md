# my-health-mobile

## 分支约定

默认直接在 `main` 分支开发，不另开功能分支。

## Agent skills

### Issue tracker

Issue 以 GitHub issues 的形式存放在本仓库，通过 `gh` CLI 读写。详见 `docs/agents/issue-tracker.md`。

### Triage labels

五个标准 triage 角色分别映射为同名标签（`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`）。详见 `docs/agents/triage-labels.md`。

### Domain docs

单上下文：仓库根目录的 `GLOSSARY.md` 与 `docs/adr/`。详见 `docs/agents/domain.md`。

### Product docs

调整提醒、记录模块或产品范围前，先读 `docs/PRODUCT.md` 与 `docs/ROADMAP.md`：前者记录为什么这样取舍和明确不做的事项，后者区分已实现与仅是候选的功能。
