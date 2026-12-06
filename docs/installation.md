# Installation

Use Minecraft Java 1.20.1, Forge 47.4.28 and Java 17. Install identical WeaversJS builds on both sides with Weavers Paradise 1.6.4.1 and KubeJS 2001.6.5-build.26. Include VortyLib 1.2.6.2, Curios 5.14.1+1.20.1, Architectury 9.2.14 and Rhino 2001.2.3-build.10. Prefer releases obtained from the credited projects. See the [version table](../README.md#installation-and-compatibility) and [upstream links](../CREDITS.md).

1. Start a copied instance with the JARs and verify Forge lists WeaversJS. Load a world and inspect the KubeJS server log for recipe schema registration.
2. Install one server-script example at a time. Reload using `/reload` or restart. Scripts in `startup_scripts` and the restart-only files require a game or dedicated server process restart.
3. Start both peers with identical stencil and effect definitions. Install JEI only where needed for viewing. Any other mod in a chosen pack can independently impose peer matching rules.
4. Start with native payment. Test experimental authoring with the coordinated [example kits](../examples/README.md) and [recovery procedure](settlement-recovery.md) in copies.

The standalone JAR contains original code and resources. Dependencies are obtained separately. [Multiplayer](multiplayer.md) · [Building](../BUILDING.md)
