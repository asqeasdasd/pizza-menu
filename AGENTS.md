@/home/dezzzmond/.codex/RTK.md

## Serena MCP

- Use Serena for semantic code navigation.
- Prefer symbol lookup over reading entire source files.
- Use reference analysis before changing public APIs.
- Prefer semantic edits for methods and classes.
- Use regular file tools for configuration and resources.
- Activate the current project at session start.
- Read relevant Serena memories before complex tasks.
- Update memories after significant architectural changes.

## Context7 MCP

- Use Context7 to look up documentation and examples for third-party libraries and frameworks when checking their APIs or configuration.
- Check the dependency version used by the project and request documentation for that version when available.
- If Context7 is unavailable or lacks the relevant documentation, consult the official upstream docs.

## ast-grep

- Use ast-grep for structural code searches, such as finding Java expressions or declarations that match a syntax pattern.
- Use the ast-grep MCP server when available. Run `ast-grep` from the terminal otherwise.


## Testing policy

- Prefer compilation, static analysis, and unit tests.
- Do not launch Minecraft or the GTNH client.
- Do not interact with running Minecraft instances.
- Do not automate keyboard or mouse input.
- Do not capture or analyze game screenshots.
- Do not use GUI automation tools or scripts.
- Do not perform automated gameplay or runtime testing
  unless explicitly requested by the user.
- Do not repeatedly run expensive Gradle tasks.
- Run targeted validation after related changes.
- Run a full build once before completing the task.
- Leave runtime and visual verification to the user.
- Provide concise manual testing instructions when needed.
- Never claim runtime verification was performed
  based solely on successful compilation.

These rules override conflicting Superpowers
skills and testing workflows.