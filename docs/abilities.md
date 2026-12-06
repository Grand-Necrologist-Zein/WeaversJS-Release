# Opt-in native clothing abilities

The optional server file `config/weaversjs-abilities.json` controls three existing Weavers Paradise 1.6.4.1 behaviors. Place the file in the logical server's config directory and restart. Missing fields use their native values. Use integers and JSON booleans. Unknown names, repeated fields, malformed values, trailing content and files over 512 bytes reject server startup.

```json
{
  "gracefulPercent": 150,
  "toughAsNailsPercent": 125,
  "soundMuffler": true
}
```

| Field | Values | Effect |
| --- | --- | --- |
| `gracefulPercent` | Integer 0–400, default 100 | Multiplies `0.1 × enchantment level / 5`. Native original speed remains the base. |
| `toughAsNailsPercent` | Integer 0–600, default 100 | Multiplies `enchantment level / 30` up to probability one. Zero suppresses deflection even for the minimum possible roll. |
| `soundMuffler` | Boolean, default true | False skips Weavers' suppression of selected player vibrations in a regular sculk sensor listener. |

The native `itemAbilities` remains the outer gate. Policies cannot enable a path when its native gate is false and cannot admit another garment. Native equipment order, stack-aware capacity, enchantment level and event context still apply. The existing `config/weaversjs-vampirism.txt` remains the sole Vampirism authoring surface. It can coexist with this file and keeps its 0–200% rules. There is no duplicate field and hence no precedence conflict.

## Graceful and Forge event order

The pinned native handler looks for the first silk hand warmer in functional Curios, then checks remaining wear and level. It uses Forge's `getOriginalSpeed()` and writes `setNewSpeed()` in its existing Forge listener position. This is why a 150% level-three rule adds 0.09 to a base speed of 2 and gives 2.09. A zero rule retains that listener's original-speed write when the equipment qualifies. Earlier writers can still be overwritten by this native behavior, and later writers can still change the result. If you need composition with another mining integration, check its event priority and base calculation before choosing a rule.

## Tough as Nails and Sound Muffler

For Tough as Nails, vanilla and Weavers still determine the collision, victim, first native jeans stack, native roll source, comparison, deflection motion and projectile owner. A positive modified threshold is inclusive just like the original. The default and explicit 100 return the native float and use the native roll once at its original site. Any out-of-range authored multiplier rejects startup. The effective probability stays between zero and one, including unusual stored enchantment levels.

Sound Muffler changes only the native gate inside the regular sculk sensor vibration-user callback. Its baseline uses wool legwear for step and landing and wool gloves for supported block interactions. Disabling the filter resumes the listener's lower-level vanilla checks. Mob-sourced and unrelated events continue through ordinary routing. Bell footsteps, Cat Ring hurt audio, the player sculk visual pulse and other sensor/listener implementations have separate owners.

Weavers implements these latter two mechanics as woven handlers. The add-on finds each exact native method owner and validates its descriptor and instruction shape after weaving. Only the existing probability scalar or global filter gate goes through the policy. The pinned targets deliberately fail on an absent or ambiguous match. Other mods editing these exact handlers require separate interoperability qualification.

## Sides and lifecycle

The Forge ability login channel is version 1. It carries two validated integers and is independent of existing dye and durability channels. The logical server owns the settings. The client binds the copy to its active connection and discards it on logout. A dedicated server has no client class reference in the policy service. Sound filtering stays on the server. Use matching builds and match the native common `itemAbilities` setting on both installations for the two native handlers that can run on both sides. The new channel requires a matched capability peer. Integrated tests and a dedicated local cold run do not qualify remote prediction, mismatch handling or disconnect/reconnect.

Water Strider stays on its native movement path. Movement semantics, normal equipment synchronization and authenticated prediction need their own qualification before authoring an additional control. These settings are vanilla/Forge lifecycle configuration. KubeJS continues to expose only the existing scripting contracts.

## Ordinary enchantment authoring

The pinned KubeJS startup registry can create a new enchantment with its own rarity, vanilla category, slots, level and enchanting power range, compatibility and application callbacks, discovery and trade flags, and ordinary vanilla attack/hurt callbacks. These are useful for a new independent enchantment. The pinned `BasicEnchantment.canEnchant` callback broadens a new enchantment's vanilla classification after the built-in check. Forge's enchanting table can still consult the target item's table predicate. The native Weavers enchantments have their own overrides. A new ID or a changed Curios item tag does not gain a native Weavers effect.

```js
StartupEvents.registry('enchantment', event => {
    event.create('example:spindle_familiarity')
.uncommon()
.breakable()
.minLevel(1)
.maxLevel(2)
.minCost(level => 10 * level)
.maxCost(level => 10 * level + 12);
});
```

Use this example for a distinct registry identity and ordinary book acquisition. Implement an independent effect only in the event contract required by that effect. To author existing enchantment metadata on detached stacks, use the ordinary KubeJS stack operations or the [native scope](#tough-as-nails-and-sound-muffler). No runtime hook in WeaversJS exposes arbitrary ability callbacks.

## Vampirism

Write a whole number from 0 through 200 to `config/weaversjs-vampirism.txt` and restart. For example, 175 applies a 175% multiplier at the native heal call site. Native equipment and target checks still decide when healing occurs. [Configuration example](../examples/config/weaversjs-vampirism.txt)
