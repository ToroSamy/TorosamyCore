## Contact Author

- qq: 1364596766
- website: https://www.torosamy.net

## License

[GPL-3.0 license](./LICENSE)

## 共享父 POM

整个插件生态的父 POM（`net.torosamy:torosamy-maven-parent`）单独放在 [torosamy-maven-parent](https://github.com/ToroSamy/torosamy-maven-parent) 仓库，本仓库通过 `<relativePath>../torosamy-maven-parent/pom.xml</relativePath>` 引用。

它统一管理各插件依赖的版本、`plugin.yml` 公共文本与 Maven 仓库配置，修改后对整个生态生效（不发布到 Maven 仓库）。

## 版本与发布

推送到 `main` 后由 `.github/workflows/release.yml` 自动发布：版本号由 `.github/scripts/next-version.sh` 依据 `v*` tag 与提交内容计算，构建成功后创建 `v<version>` tag 与 Release 并附 `TorosamyCore-<version>.jar`。

插件构建时取本仓库「已发布最高 tag」与父 POM 里声明的版本，**两者取较新者**；正常情况下一旦发布过 tag，插件就只按 tag 走。因此本仓库发版后插件会自动跟随，既不需要修改插件仓库，也不需要回写父 POM。

父 POM 里的 `<TorosamyCore.version>` 只是本地/IDE 的约定值，需要时手动改一行即可，不改也不影响 CI。

## 本地构建插件

在插件目录下执行：

```powershell
.\..\torosamy-maven-parent\tools\build-local.ps1
```

脚本会按 CI 同样的规则确定 Core 版本：有对应 tag 时用临时 worktree 构建该 tag（不打扰你的 Core 工作副本），装进本地仓库后再构建插件。可选参数：

```powershell
.\..\torosamy-maven-parent\tools\build-local.ps1 -Project ..\TorosamyPoints -MavenArgs '-DskipTests'
```
