# 11 Scripted pipeline

**Shows:** `node`, `stage`, `checkout scm`, Groovy loops, and `try`/`catch`/`finally` in
place of declarative `post`.

**Run it:** job `lessons/11-scripted-pipeline`.

**Declarative or scripted?**

| | Declarative | Scripted |
|---|---|---|
| Structure | Fixed: `pipeline`, `agent`, `stages`, `post` | Any Groovy |
| Checked before running | Yes, so typos fail in seconds | No, a typo fails when that line runs |
| Built-in options, `when`, `post`, `matrix`, restart from a stage | Yes | Write it yourself |
| Complex logic | In `script` blocks or a shared library | Anywhere |

Start with declarative. Reach for scripted, or better a shared library, only when the logic
does not fit.

**Common mistakes:** forgetting `checkout scm`; putting a `stage` outside `node` and then
running `sh` in it (there is no workspace there).
