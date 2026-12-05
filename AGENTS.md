# AGENTS.md

Personal LeetCode vault: plain Java solutions, one problem per file, no build system, test
framework or external dependencies. `CLAUDE.md` mirrors these conventions for Claude Code; where
they differ, this file wins. The repo-specific skills in `.claude/skills/` are the source of truth
for `/dsa-together`, `/dsa-review`, `/practice`, `/google-loop` and `/sync-master` — read the
matching `SKILL.md` before running one.

## Division of labour

The user writes every solution. Unless explicitly asked otherwise:

- Do **not** fill in a solution method, or rewrite one that is wrong. Point out the bug and
  let the user fix it.
- Do add, without asking: the problem URL comment, `main()` test cases, and the revision note.
- A failing test on already-accepted code is almost always a wrong expected value, not a bug.
  Never edit the solution to match an expectation.

## Layout

- `src/easy/`, `src/medium/`, `src/hard/` — LeetCode problems, by difficulty.
- `src/contests/<weekly_N|biweekly_N>/` — contest problems; package follows the full path
  (`package contests.biweekly_144;`).
- `src/interviews/<company>/` — company paraphrases, **not** LeetCode titles.
- `src/common/` — shared types (`ListNode`, `TreeNode`, `Node`, `DoubleListNode`), `Util`, and the
  `RemoveSpacesFromLeetcodeQuestionName` filename converter.
- `src/syllabus/`, `src/random/` — learning material, not problem solutions.
- `src/PRACTICE.md` — cross-machine practice tracker, not documentation.
- `src/out/` — IntelliJ build mirror, gitignored. Never edit or search it.

The IntelliJ project root is `src/` (`src/leetcode-v2.iml`), not the repo root.

## Commands

No Gradle/Maven. Compile and run from `src/`:

```bash
cd src
javac common/*.java medium/Foo.java
java medium.Foo
```

`main()` is the test harness. There is no lint or test task — don't add Maven, Gradle or a test
framework.

Derive the correct PascalCase filename from a title:

```bash
cd src
javac common/RemoveSpacesFromLeetcodeQuestionName.java
java common.RemoveSpacesFromLeetcodeQuestionName "Course Schedule II"
```

Leading digits are spelled out (`3Sum` → `ThreeSum`); hyphens and apostrophes are dropped
(`K-th` → `Kth`, `Pascal's` → `Pascals`).

Open a file in IntelliJ for the user — Terminal.app has no path handler, so a printed path
is inert:

```bash
"/Applications/IntelliJ IDEA.app/Contents/MacOS/idea" <absolute-path>
```

Use the launcher binary, **not** `open -a "IntelliJ IDEA"` (that drops the file into whichever
window was last focused). Always print the problem URL as well, as a bare unbroken URL on its own
line.

## Solution file conventions

- Filename = exact PascalCase problem title (`KokoEatingBananas.java`); variants get `V2`, `V3`.
- Order: `package` → imports → `// https://leetcode.com/problems/<slug>/` directly above
  `public class` → solution → revision-note block comment → `main()`.
- Package matches the directory path.
- `main()` instance variable is the class's first letter: `FindUniqueBinaryString F = new ...`.
- Test format: `System.out.println("Test N: " + F.method(args) + " (Expected: Y)");`.
- Use `common` helpers instead of local builders: `ListNode.createList(new int[]{...})`,
  `TreeNode.createTree(4, 2, 6, null, 3)`, `TreeNode.serialize(root)` (LeetCode level order).
- Wrap array outputs in `Arrays.toString` / `Arrays.deepToString`; sort results whose order is
  unspecified before printing.
- Design problems: outer public class = problem title (matches filename), inner `static` class =
  LeetCode's API class name verbatim, holding the methods the user pastes into LeetCode.
- `/dsa-together` scaffolds are deliberately left with an empty method body, so they do not compile
  until the user fills them in.
- Tests: LeetCode examples first, then 2–4 boundary/trap cases. At scaffold time comment only the
  input shape — never the gotcha or technique.
- LeetCode sample tests miss ties, boundaries and overflow. Verify non-example expected values
  against a throwaway brute force in the scratchpad, then delete it — never commit a brute force
  or random-input loop. Add a large-input test only if it guards something real.

## Solved-status detection

- The **filename is the only reliable signal**; most files do **not** carry a URL comment (it is a
  recent convention), so matching on the comment reports many solved problems as unsolved. Search
  `src/easy src/medium src/hard src/contests` only, matching exactly (`Foo.java` or
  `FooV[0-9].java`); never a bare prefix, since `Foo*` also matches `FooII.java`.
- Exclude `src/interviews`, `src/syllabus`, `src/random`, `src/common`, `src/out`.
- An empty scaffold or a half-written untracked draft is not a solve. Check for a method body;
  an untracked file only counts if the user says so or it appears in recent accepted submissions.
- `Design ...` problems are usually filed under the API class name (`PhoneDirectory`, `LFUCache`,
  `Trie`, `MedianFinder`), not the title. Probe the bare class name before concluding unsolved.
- The repo under-reports: roughly 100 problems are accepted on LeetCode but never committed,
  concentrated in Blind-75 / Top-150 topics. A clean repo miss means "not in the repo", not
  "not solved" — use the recent-AC list and the LeetCode profile for those.

Problem metadata comes from the LeetCode MCP server. `.mcp.json` is **Claude Code's format,
which OpenCode does not read**; the same server is registered for OpenCode under `mcp.servers`
in `opencode.json` (verify with `opencode mcp list`). In OpenCode the tools are
`tools.leetcode.get_problem`, `search_problems`, `get_recent_ac_submissions`, etc. — not the
`mcp__leetcode__*` names the skills use. Responses are nested: `get_problem` puts its fields
under `problem`, and recent ACs under `submissions.data.recentAcSubmissionList`. Never
`WebFetch` leetcode.com (403 behind auth). Premium problems return `content: null`; read the
statement read-only through the user's logged-in Chrome, per the `dsa-together` skill.

## Git rules (easy to get wrong)

- **Never commit or push unless that message asks for it.** The user batches solutions.
  The only exceptions are a pasted accepted solution for backfill and `/practice`'s own
  `PRACTICE.md` update — see the skills.
- Stage only the named solution files, plus `src/PRACTICE.md` when it has uncommitted changes.
  Never `git add -A`: untracked drafts and `.claude/settings.local.json` must stay out.
- Commit message is class names joined by ` , `, with no prefix or description:
  `CountNumberOfTexts , InverseCoinChange`. `PRACTICE.md` commits use `PRACTICE.md: <numbers>`
  or `PRACTICE.md: refresh`.
- **Never add `Co-Authored-By`, `Generated with Claude Code`, or any attribution line.**
- Solutions go to the current month branch (`{month}-{year}-{machine}`, e.g.
  `december-2026-mac-mini-m4`), never master.
  `src/PRACTICE.md` alone goes straight to master, via the worktree + three-way merge flow in
  `.claude/skills/practice/SKILL.md`.
- Before committing, `git fetch` and check `origin/master` and the remote branch for
  `PRACTICE.md` changes from other machines. Merge conflicts: keep sections from both sides,
  keep the later `☑`, regenerate the header counts.
- `/sync-master` is a real `git merge master`, never `rebase` — the monthly branch is pushed.
- Machine-local or generated, never commit: `.claude/settings.local.json`, `.idea/`, `*.iml`,
  `*.xml`, `src/out/`, `*.class`.

## Monthly branch check

On the first use of a session in a new month, compare the branch with the date before acting.
If the `{month}-{year}` prefix differs, say so in one line and **offer** to cut
`{month}-{year}-{machine}` — never silently, since the old branch may hold unmerged work.
Before cutting, confirm the old branch is merged (`git rev-list --count origin/master..<old-branch>`
is `0`); if it is ahead, flag it. Keep the machine suffix exactly, including case (e.g. `M1`).
Never delete an old month branch.

## Other

- `MIGRATION.md` documents a one-time per-machine repo move; ignore it unless the task is
  about moving the repo.
- `.claude/settings.local.json` is machine-local and never committed.
