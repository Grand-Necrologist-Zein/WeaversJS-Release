# Credits and notices

WeaversJS is maintained by **Grand-Necrologist-Zein**. The project owner drew the original ram icon by hand. The promotional banner is an AI-assisted composition based on that hand-drawn artwork. The [project source license](LICENSE) covers the release's marked source files. Project branding is supplied with this package for its documented use. A separate grant to reuse the brand or imply endorsement is outside the source license.

## Primary integration targets

- **Weavers Paradise**, by **Vortianski**. Its workstations, equipment, grade data, dye mechanics and rendering give this integration its native behavior. The tested upstream artifact declares MIT. [Official project](https://www.curseforge.com/minecraft/mc-mods/weavers-paradise)
- **KubeJS**, created by **LatvianModder** and maintained by the KubeJS team. The 1.20.1 Forge build declares LGPLv3. Its schemas, registries and events support pack scripting. [Official project](https://github.com/kube-mods/kubejs)

## Required dependencies

- **Minecraft Java Edition**, by Mojang Studios. Minecraft's own terms govern the game. [Minecraft EULA](https://www.minecraft.net/en-us/eula) · [Usage guidelines](https://www.minecraft.net/en-us/usage-guidelines)
- **Minecraft Forge**, by the Forge contributors. The 1.20.x Forge license is LGPL 2.1. [Official source and license](https://github.com/MinecraftForge/MinecraftForge/blob/1.20.x/LICENSE.txt)
- **Rhino**, by the Mozilla Rhino contributors and **latvian.dev** for the KubeJS fork. The tested fork declares MPL-2.0. [KubeJS fork](https://github.com/kube-mods/rhino) · [Mozilla Rhino](https://github.com/mozilla/rhino)
- **Architectury API**, by **shedaniel** and the Architectury contributors. The pinned build declares LGPLv3. [Official repository](https://github.com/architectury/architectury-api)
- **VortyLib**, by **Vortianski**. The pinned build declares MIT. [Official project](https://github.com/Vortianski/VortyLib)
- **Curios API**, by **TheIllusiveC4** and contributors. The tested Forge build declares LGPL-3.0-or-later. [Official repository](https://github.com/TheIllusiveC4/Curios)

## Optional integrations

- **Just Enough Items**, by **mezz** and contributors, MIT. WeaversJS can optionally adjust the two native Weavers category displays on JEI 15.56.0.205. [Version-family license](https://github.com/mezz/JustEnoughItems/blob/1.20.1/LICENSE.txt)
- **LootJS**, by **AlmostReliable**, LGPL-3.0. Its ordinary loot modifiers are an optional authoring path. [Official repository](https://github.com/AlmostReliable/lootjs)

## Development and authoring tools

- **ProbeJS**, by **Prunoideae**, also listed as **Amygdaloideae** on CurseForge. Its pinned 6.0.1 Forge build declares GPLv3 and generates KubeJS declarations. Later branches and project listings can use different terms. [Official file listing](https://www.curseforge.com/minecraft/mc-mods/probejs/files)
- **SpongePowered Mixin**, MIT, and **ASM** by the OW2 ASM contributors, BSD-3-Clause. Forge supplies the runtime tooling for narrowly targeted integration. [Mixin](https://github.com/SpongePowered/Mixin) · [ASM](https://asm.ow2.io/)
- **Eclipse Temurin**, **OpenJDK** and **Python** contributors provide the pinned compiler and build tooling. [Adoptium](https://adoptium.net/) · [Python](https://www.python.org/)

## Technical research references

- **KubeJS Iron's Spells**, also known as **Iron's Spells JS**, by **sentwayfarer**, MIT. Its public extension architecture was a reference for integration design. [Official repository](https://github.com/sentwayfarer/irons_spells_js)
- The public KubeJS recipe schema, Forge networking and native Weavers Paradise interfaces informed compatibility decisions. These projects retain their own license and authorship.

## Other acknowledgements

The pack authors and reviewers who checked authoring, runtime behavior and recovery helped establish the documented support boundaries. WeaversJS combines independently written integration code with references to upstream APIs and resources obtained at runtime. The package includes no upstream game binaries, mod JARs or native artwork. Compatibility references imply no affiliation or endorsement.
