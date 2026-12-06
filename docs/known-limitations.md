# Alpha support and open qualifications

The release target is Minecraft 1.20.1 with Forge 47.4.28 and the [pinned dependencies](installation.md). Accepted qualification covers bounded recipe authoring and payment, quality and compatible durability rules, selected native visual layouts, server observations and specific decorative and equipment paths. The scoped 1.0.0-alpha.1 smoke verifies startup, save, recipe registration, representative spinner payment, JEI and Forge compatibility on localhost. The build is qualified on Windows x64.

## Experimental authored settlement

Opting into table, barrel or tagged armor-lootbox settlement introduces additional recovery concerns. A split save lost an item after apparent completion and incident retirement. A marker records prepared intent and uncertain state. It cannot make individual Minecraft region and player saves crash-atomic. Completion callbacks are best-effort observations and provide no automatic replay, exactly-once progression or reconciliation. Two synchronous incident-store writes can cause storage-dependent tick stalls. Sustained or concurrent throughput remains open. Use complete stopped backups and explicit operator reconciliation. [Recovery playbook](settlement-recovery.md)

## Multiplayer, visuals and native behavior

Prior actual multiplayer qualification used one authenticated loopback player. Two simultaneous authenticated players, unexpected interruption during payment, WAN latency and server switching under concurrent load remain outside this support statement. Water Strider prediction and authenticated skin-service rendering remain open. Some broader UI layouts obstruct the bottle view or the held Blahaj. Native glove exhaustion, player-plushie custody, malformed profiles and stale asynchronous callbacks remain independent reliability concerns.

Input-sensitive crafting has limited static preview in JEI. Use information pages and verify actual inputs and outputs. The minigame seed experiment did not establish the natural attainability of score 100. Carefully choose supported score intervals. [Crafting and viewer scope](jei.md)
