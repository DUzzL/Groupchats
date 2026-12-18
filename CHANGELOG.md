# Changelog

## beta3-26.4.1

- Support Minecraft 26.4.1. The mod now loads on 26.4 and 26.4.1; beta2-26.4 required exactly 26.4 and was refused by Fabric Loader on 26.4.1.
- Build against Minecraft 26.4.1 and Fabric API 0.170.0+26.4.1.
- Hide `/gc` and `/groupchat` subcommands from tab completion when the player lacks the permission to run them.

## beta2-26.4

- Update to Minecraft 26.4, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4, Fabric Loom 1.20.2 and Gradle 9.9.4.
- Bundle Fabric Permissions API 0.7.2, which supports the 26.4 command system.
- Port command requirements to Fabric permission predicates and player-name, group and alias completion to server-side suggestions, as required by the reworked 26.4 command tree. Color completion is now sent to the client as a fixed list.
- 26.4 no longer computes server-side tab completion for the console; console commands themselves are unchanged.

## beta2-26.3

- Update Minecraft and Fabric API compatibility to 26.3.
- Carry forward the player-name completion fix from the 26.2 maintenance branch.

## beta2-26.2

- Prevent player-name Tab completion from throwing when Brigadier supplies a command context without a `group` argument.
- Keep suggestions for valid group command paths and add a regression check for the missing-argument context.

## 1.2.1+26.2

- Allow `chat_log_retention_hours = -1` to disable moderation logging; use it as the default for new or missing settings.
- Skip log creation, writes and cleanup while disabled, preserving normal chat delivery and any existing logs.
- Keep existing positive retention settings. Reject `0` with an error explaining the `-1` option.

## 1.2.0+26.2

- Add optional LuckPerms support through the bundled Fabric Permissions API 0.7.0.
- Add individual permission nodes for all player actions and four separate administrative actions. Preserve the existing defaults when permissions are unset, and respect explicit denials even for operators.
- Add the `groupchat.max-owned-groups` meta override for players and inherited ranks, including offline transfer recipients. Retain the TOML limit as the default.
- Load offline permissions without blocking the server thread; reject failed or timed-out lookups. Recheck permissions, group roles and confirmation state before applying the action.
- Fix a null-player exception when the console requested completion for `/gc `.
- Restrict player-name suggestions to the corresponding group role and administrative action. A grant of `groupchat.admin.list` alone cannot reveal a group's membership through ordinary transfer suggestions.
- Add permission, metadata and asynchronous lookup regression coverage. Keep all player-facing text and code comments in English.

See [PERMISSIONS.md](PERMISSIONS.md) for setup and [TESTS.md](TESTS.md) for verification and remaining manual checks. Existing configuration and world data remain compatible.
