# Native garment owners

Each ID has the `weaversparadise:` namespace. This table is in durability protocol 2 order. The pinned 1.6.4.1 classes directly declare the Forge `getMaxDamage(ItemStack)` overload. Bytecode inspection found no bar-width override on these owners or their four native parent classes. All have the inherited Forge item calculation. WeaversJS uses the same scoped Mixin on each owner. It overrides capacity only for a selected rule and limits an exhausted configured garment's width to zero.

| Item path | Method owner | Immediate native superclass | Native capacity |
|---|---|---|---:|
| `cap` | `CapItem` | `SingleSidedClothingArmorItem` | 75 + 15q |
| `cotton_cape` | `CapeCottonItem` | `SingleSidedClothingItem` | 60 + 10q |
| `cotton_crop_top_long_sleeved` | `CottonCropTopLongSleevedItem` | `SingleSidedClothingArmorItem` | 140 + 10q |
| `cotton_hoodie` | `CottonHoodieItem` | `SingleSidedClothingArmorItem` | 140 + 10q |
| `hand_warmers_cotton` | `HandWarmersCottonItem` | `DoubleSidedClothingArmorItem` | 40 + 10q |
| `hand_warmers_silk` | `HandWarmersSilkItem` | `DoubleSidedClothingArmorItem` | 32 + 8q |
| `hand_warmers_wool` | `HandWarmersWoolItem` | `DoubleSidedClothingArmorItem` | 48 + 12q |
| `long_sleeve_cotton` | `LongSleeveCottonItem` | `SingleSidedClothingArmorItem` | 140 + 10q |
| `overalls` | `OverallsItem` | `SingleSidedClothingArmorItem` | 80 + 10q |
| `pants_cotton` | `PantsCottonItem` | `SingleSidedClothingArmorItem` | 80 + 10q |
| `pants_jeans` | `PantsJeansItem` | `SingleSidedClothingArmorItem` | 120 + 15q |
| `pants_silk` | `PantsSilkItem` | `SingleSidedClothingArmorItem` | 64 + 8q |
| `pants_wool` | `PantsWoolItem` | `SingleSidedClothingArmorItem` | 96 + 12q |
| `pompon_hat` | `PomponHatItem` | `SingleSidedClothingArmorItem` | 50 + 10q |
| `poncho` | `PonchoItem` | `SingleSidedClothingArmorItem` | 80 + 10q |
| `shirt_cotton` | `ShirtCottonItem` | `SingleSidedClothingArmorItem` | 140 + 10q |
| `shirt_silk` | `ShirtSilkItem` | `SingleSidedClothingArmorItem` | 112 + 8q |
| `silk_cape` | `CapeSilkItem` | `SingleSidedClothingItem` | 48 + 8q |
| `sweater_wool` | `SweaterWoolItem` | `SingleSidedClothingArmorItem` | 168 + 12q |
| `t_shirt` | `TShirtItem` | `SingleSidedClothingArmorItem` | 80 + 10q |
| `tank_top` | `TankTopItem` | `SingleSidedClothingArmorItem` | 64 + 8q |
| `thigh_highs_cotton` | `ThighHighsCottonItem` | `DoubleSidedClothingItem` | 60 + 10q |
| `thigh_highs_silk` | `ThighHighsSilkItem` | `DoubleSidedClothingItem` | 48 + 8q |
| `thigh_highs_wool` | `ThighHighsWoolItem` | `DoubleSidedClothingItem` | 72 + 12q |
| `ushanka` | `UshankaItem` | `DoubleSidedClothingArmorItem` | 48 + 12q |
| `wool_cape` | `CapeWoolItem` | `SingleSidedClothingItem` | 72 + 12q |
| `wool_hoodie` | `WoolHoodieItem` | `SingleSidedClothingArmorItem` | 140 + 10q |
| `wool_vest` | `WoolVestItem` | `SingleSidedClothingArmorItem` | 96 + 12q |

The four parent classes are outside the target set. These items from the native audit also retain their original paths.

| Excluded group | Audited IDs |
|---|---|
| Fixed-capacity clothing | `skirt_cotton`, `choker`, `leather_gloves` |
| Material-linked jewelry | `bell`, `cat_ring`, `fish`, `heart`, `plate`, `ring` |
| Cosmetics and lootbox | `armor_lootbox`, `astolfo_cosmetics`, `bridget_cosmetics`, `expie_cosmetics`, `felix_cosmetics`, `gabriel_cosmetics`, `gaster_cosmetics`, `giselle_cosmetics`, `griffith_cosmetics`, `jaya_utomo_cosmetics`, `mikkela_cosmetics`, `minos_prime_cosmetics`, `niko_cosmetics`, `ralsei_cosmetics` |
| Tools | `needle`, `needle_with_thread`, `weavers_shears` |

Other Weavers items and all other mods' items stay outside the allowlist. Including an excluded item in a mixed Forge tag adds no rule for it. An exact selector naming it fails validation.

The formulas above describe the audited native implementation at valid grades. Native handling of malformed grades is unchanged for an unconfigured item. The [configured grade rules](durability.md) apply only to an item selected by the frozen table.
