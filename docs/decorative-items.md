# Plushie identity and decorative state

Minecraft 1.20.1, Forge 47.4.28 and Weavers Paradise 1.6.4.1 register two items implementing the native plushie marker. Each is a rare, single-stack block item. Their item, block and renderer owners, stored types, template defaults and registered identifiers are enumerated in the [state catalogue](catalogues/plushie-catalogue.json).

## Acquiring and naming player plushies

The native global loot modifier checks the queried table’s path for the prefix `chests/`. Its stock resource supplies a 5% condition. The native Blahaj appears in the miscellaneous creative tab with a default template and dye variants. The audited stock data supplied no Blahaj survival crafting or block-loot resource. Its block class implements survival drops directly.

The native rename recipe consumes the matched inputs and creates a fresh profile bearing the token’s hover name and a new UUID. An unnamed token selects `Steve`. A custom recipe with no token uses its declared output. A plushie’s `display.Name` labels the item in inventory. The independent `SkullOwner.Name` is the player identity used by native code. Renaming the item display alone leaves its profile intact. [Native recipe contract](recipes.md)

## Player profile, projection and custody

`SkullOwner` must be a compound. A complete named UUID profile with a texture property is accepted synchronously. A missing owner or legacy string yields a fresh Steve fallback UUID on item inspection and an empty owner on placement. A name-only compound remains named with no UUID after a local cache miss. A UUID-only profile retains its UUID. An empty compound raised a native null-profile exception during native item construction. Authors should omit the owner entirely or supply a meaningful compound.

Native item rendering consults the skin manager for the profile texture and slim metadata. For an unavailable skin, it uses a UUID-based default texture and the wide item model. The placed renderer reads the entity profile, uses the UUID-based default model as well as the texture on fallback, and skips the model when the placed profile is absent. Normal resource packs can override an existing local asset. Registering a new profile transport, texture identity or custom model requires separate design. Online lookup, signed profile verification and remote slim-skin display remain unqualified.

Normal placement stores the profile and the 16-way horizontal rotation. Creative pick reconstructs a new item from the profile. Neither pathway carries the original outer display name or arbitrary item tags through the block. Native survival breaking can remove the block without returning the player plushie. The opt-in vanilla block loot table restored one profile-bearing item through actual survival breaking, pickup and repeat placement. It can copy only the fields present in the block entity. A pack needing archival custody of outer item metadata needs a separately reviewed storage change.

Native asynchronous lookup may apply an older profile after a reassignment of the same live block entity. Survival drops, malformed profiles and stale callbacks remain upstream reliability boundaries.

## Blahaj

Start with the item's native default instance. `WeaversDyes.inspect`, `withBottle` and `resetRegion` accept the four double-sided regions. Keep inventory payment in the owning recipe or loot operation. [Detached helper example](../examples/server_scripts/decorative_items.js)

Native placement copies the held stack into the block entity and sets its count to one. Its save, update packet, native clone and survival drop use that stack. The tested dye, light, stencil, quality, display and arbitrary marker fields survived placement, actual creative pick, survival pickup, repeated placement, chunk reload and independent cold restoration. Third-party item capabilities require their own qualification.

Both the item and placed renderer use the same native Blahaj model renderer. It reads the four dye regions, looks up the two texture groups and draws the uncolored detail pass. The stock default associations draw the base layers with their native colors. Overlay rendering needs a registered association enabling the overlay. Loose mask assets alone do not establish such a mapping. The wearable stencil catalogue does not admit Blahaj. Ordinary NBT and resource packs can set already-consumed values or replace an existing resource. Native rendering determines which regions, secondary colors and light values become visible for a given effect. The red primary color was measured on the held item and placed model. Independent visual isolation of every secondary color, stencil and light combination, world illumination, and new decorative stencil registration remain outside this evidence.
