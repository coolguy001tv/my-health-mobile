# Issue tracker：GitHub

本仓库的 issue 与 spec 都以 GitHub issue 的形式存在。所有操作使用 `gh` CLI。

## 约定

- **创建 issue**：`gh issue create --title "..." --body "..."`。多行正文用 heredoc。
- **读取 issue**：`gh issue view <number> --json number,title,body,labels,comments`。
- **列出 issue**：`gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'`，配合适当的 `--label` 与 `--state` 过滤。
- **将 issue 设为父 issue 的子 issue**：`gh issue create --parent <parent> ...`，或事后执行 `gh issue edit <parent> --add-sub-issue <child>`（`gh` 2.94+）。更老的 `gh`：`gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>`（数据库 id，见下方 **Blocking**）。若无法使用 sub-issue，在子 issue 正文顶部写 `Part of #<parent>`。
- **Blocking**：GitHub 原生的 **issue 依赖**，这是规范且在 UI 中可见的表示方式。用 `gh issue create --blocked-by <n>,<n> ...` 或 `gh issue edit <child> --add-blocked-by <blocker>` 添加边（`gh` 2.94+）。更老的 `gh`：`gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`，其中 `<blocker-db-id>` 是阻塞方的数值 **数据库 id**（`gh api repos/<owner>/<repo>/issues/<n> --jq .id`，**不是** `#number` 或 `node_id`）。依赖功能不可用时，退化为在子 issue 正文顶部写 `Blocked by: #<n>, #<n>`。当所有阻塞方都关闭时，该 ticket 即解除阻塞。
- **统计未关闭的阻塞方**：`gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by`（只计未关闭的阻塞方；为 0 表示可以开工）。`gh issue view <n> --json blockedBy` 也会列出已关闭的阻塞方，需过滤：`--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`。
- **评论 issue**：`gh issue comment <number> --body "..."`
- **添加 / 移除标签**：`gh issue edit <number> --add-label "..."` / `--remove-label "..."`
- **关闭**：先用 `gh issue comment <number> --body "..."` 写明原因，再 `gh issue close <number>`。对已关闭的 issue 执行 `gh issue close --comment` 会丢弃评论但仍返回 0。

仓库可从 `git remote -v` 推断；在 clone 内运行 `gh` 时会自动推断。

只向用户自己的仓库提交 issue。切勿向 `mattpocock/skills`（这些 skill 的来源仓库）提交，除非用户拥有它。在 fork 中，`gh` 可能默认指向 upstream 父仓库，因此每次会话首次 `gh issue create` 之前，先用 `gh repo view --json nameWithOwner` 检查目标，若不是用户的仓库则与用户确认。

## 把 PR 当作 triage 入口

**PR as a request surface: no.** _（若本仓库把外部 PR 当作功能请求，改成 `yes`；`/triage` 会读取此标记。）_

当设为 `yes` 时，PR 走与 issue 相同的标签和状态流程，使用对应的 `gh pr` 命令：

- **读取 PR**：`gh pr view <number>`，然后 `gh pr view <number> --comments`（非 TTY 下 `--comments` 只打印评论、不打印正文），以及 `gh pr diff <number>` 查看 diff。
- **列出待 triage 的外部 PR**：`gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`。
- **评论 / 打标签 / 关闭**：`gh pr comment`、`gh pr edit --add-label`/`--remove-label`、`gh pr close`。

GitHub 的 issue 与 PR 共用编号空间，因此裸 `#42` 可能是两者之一：先用 `gh pr view 42` 解析，失败则退回 `gh issue view 42`。

## 当 skill 说「publish to the issue tracker」

创建一个 GitHub issue。

## 当 skill 说「fetch the relevant ticket」

按上文 **读取 issue** 的方式读取。

## Wayfinding 操作

供 `/wayfinder` 使用。**map** 是一个 issue，**child** issue 是其中的 ticket。

- **Map**：单个 issue，打上 `wayfinder:map` 标签，正文包含 Notes / Decisions-so-far / Fog。`gh issue create --label wayfinder:map`。
- **Child ticket**：作为 GitHub sub-issue 链接到 map（见 **将 issue 设为父 issue 的子 issue**）。sub-issue 不可用时，把 child 加入 map 正文的任务列表，并在 child 正文顶部写 `Part of #<map>`。标签：`wayfinder:<type>`（`research`/`prototype`/`grilling`/`task`）。认领后，将 ticket 指派给驱动的开发者。
- **Blocking**：见 **约定** 下的 **Blocking**。
- **Frontier 查询**：列出 map 的未关闭 child（`gh issue list --state open`，限定为 map 的 sub-issue / 任务列表），剔除存在未关闭阻塞方（见 **统计未关闭的阻塞方**，或 `Blocked by` 行中有未关闭 issue）或已有指派者的条目；按 map 顺序取第一个。
- **认领**：`gh issue edit <n> --add-assignee @me`，这是本次会话的第一次写操作。
- **解决**：`gh issue comment <n> --body "<answer>"`，然后 `gh issue close <n>`，最后把上下文指针（摘要 + 链接）追加到 map 的 Decisions-so-far。
