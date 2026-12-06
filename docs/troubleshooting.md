# Troubleshooting and recovery

- Check the Minecraft and KubeJS server log for changed versions, serializers owned by another integration, validation failures and missing registry entries. Confirm that authored recipe IDs are unique and the input matches only the intended station recipe.
- Compare exact versions and registered stencils/effects when Forge flags an incompatible peer. Keep server policy and synced recipe data authoritative. An asset missing on one client can affect its appearance.
- For an uncovered score, consult the effective recipe and the station's actual queue. The optional weaving provider can refund a paid unsupported round. Review continued play before enabling such tiers.
- When a new durability rule lowers capacity, preserve the prior rule and raw damage. Use an independently tested detached migration, followed by the owning inventory operation if approved.
- Keep a cleanly stopped snapshot of the entire world together with player and region files, incident data, dependencies, configuration and scripts. Reopen a copy independently and confirm held stacks, inventory, station slots and real payments. Preserving the evidence can clarify an incident, but an older snapshot can still omit subsequent legitimate changes.

For a hold, run `/weaversjs-settlement list` as a level-four operator. Compare actual custody and keep the concern open if the evidence is insufficient. After physical reconciliation, run `/weaversjs-settlement resolve <incident-uuid>`. This clears the marker and performs no payment. [Full operator procedure](settlement-recovery.md)
