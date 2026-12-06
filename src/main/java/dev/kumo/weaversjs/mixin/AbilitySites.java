package dev.kumo.weaversjs.mixin;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Weavers Paradise 1.6.4.1 implements arrow deflection and sensor filtering as mixins.
 * Mixin renames merged handlers based on the launch session. Resolve just the two
 * pinned owners and their instruction shapes after weaving, avoiding generated names,
 * duplicate listeners or copies of native gameplay logic.
 */
public final class AbilitySites implements IMixinConfigPlugin {
    private static final String POLICY = "dev/kumo/weaversjs/AbilityPolicy";
    private static final String ARROW_OWNER = "xox.labvorty.weaversparadise.mixins.AbstractArrowMixin";
    private static final String SENSOR_OWNER = "xox.labvorty.weaversparadise.mixins.SculkBlockEntityMixin";
    private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    /** Gate optional client mixins by loader metadata before Mixin resolves JEI descriptors. */
    @Override public boolean shouldApplyMixin(String targetClass, String mixinClass) {
        if (!mixinClass.endsWith(".ClothJeiDisplay") && !mixinClass.endsWith(".SpinnerJeiDisplay")) return true;
        return net.minecraftforge.fml.loading.FMLLoader.getLoadingModList().getMods().stream()
            .anyMatch(mod -> mod.getModId().equals("jei") && mod.getVersion().toString().equals("15.56.0.205"));
    }
    @Override public void acceptTargets(Set<String> targets, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}

    /** ASM runs after normal injection. A missing or ambiguous match fails loudly. */
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        if (mixin.equals("dev.kumo.weaversjs.mixin.ArrowAbilitySite")) patchArrow(node);
        if (mixin.equals("dev.kumo.weaversjs.mixin.SculkAbilitySite")) patchSensor(node);
    }

    private static MethodNode merged(ClassNode node, String owner, String descriptor, String nativeName) {
        var matches = node.methods.stream().filter(m -> m.desc.equals(descriptor) && m.name.contains(nativeName))
            .filter(m -> m.visibleAnnotations != null && m.visibleAnnotations.stream()
                .anyMatch(a -> a.desc.equals(MERGED) && a.values != null && a.values.contains(owner))).toList();
        if (matches.size() != 1) throw new IllegalStateException("Expected one native ability handler " + owner);
        return matches.get(0);
    }

    /** Keep the original roll, handler ordering, projectile ownership and velocity writes. */
    private static void patchArrow(ClassNode node) {
        var method = merged(node, ARROW_OWNER,
            "(Lnet/minecraft/world/entity/player/Player;Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;"
                + "Ltop/theillusivec4/curios/api/type/capability/ICuriosItemHandler;)V", "$deflectOnHit$1");
        var comparison = unique(method, insn -> {
            if (!(insn instanceof LdcInsnNode constant) || !Float.valueOf(30.0F).equals(constant.cst)) return false;
            var divide = next(insn);
            if (divide.getOpcode() != Opcodes.FDIV || !(next(divide) instanceof VarInsnNode store)
                || store.getOpcode() != Opcodes.FSTORE) return false;
            var player = next(store);
            var random = next(player);
            var roll = next(random);
            var load = next(roll);
            return player instanceof VarInsnNode slot && slot.getOpcode() == Opcodes.ALOAD && slot.var == 1
                && call(random, "net/minecraft/world/entity/player/Player", "m_217043_", "()Lnet/minecraft/util/RandomSource;")
                && call(roll, "net/minecraft/util/RandomSource", "m_188501_", "()F")
                && load instanceof VarInsnNode threshold && threshold.getOpcode() == Opcodes.FLOAD
                && threshold.var == store.var && next(load).getOpcode() == Opcodes.FCMPL;
        });
        // FDIV leaves the native probability on the stack. Supply the victim as context.
        insert(method, next(comparison), 1, "deflectionThreshold", "(FLnet/minecraft/world/entity/player/Player;)F");
    }

    /** Skip the Weavers filter at its existing config gate. Vanilla listener routing still runs. */
    private static void patchSensor(ClassNode node) {
        var method = merged(node, SENSOR_OWNER,
            "(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent;"
                + "Lnet/minecraft/world/level/gameevent/GameEvent$Context;"
                + "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;)V", "$disableVibration");
        var gate = unique(method, insn -> insn instanceof FieldInsnNode field
            && field.getOpcode() == Opcodes.GETSTATIC
            && field.owner.equals("xox/labvorty/weaversparadise/configs/CommonConfig")
            && field.name.equals("ITEM_SPECIAL_ABILITIES")
            && call(next(insn), "net/minecraftforge/common/ForgeConfigSpec$BooleanValue", "get", "()Ljava/lang/Object;")
            && next(next(insn)).getOpcode() == Opcodes.CHECKCAST
            && call(next(next(next(insn))), "java/lang/Boolean", "booleanValue", "()Z")
            && next(next(next(next(insn)))).getOpcode() == Opcodes.IFNE);
        insert(method, next(next(next(gate))), 1, "sculkMuffler", "(ZLnet/minecraft/server/level/ServerLevel;)Z");
    }

    private static AbstractInsnNode unique(MethodNode method, Predicate<AbstractInsnNode> predicate) {
        var matches = java.util.Arrays.stream(method.instructions.toArray()).filter(predicate).toList();
        if (matches.size() != 1) throw new IllegalStateException("Unexpected native ability bytecode in " + method.name);
        return matches.get(0);
    }

    private static AbstractInsnNode next(AbstractInsnNode insn) {
        var node = insn.getNext();
        while (node != null && node.getOpcode() < 0) node = node.getNext();
        return node;
    }

    private static boolean call(AbstractInsnNode node, String owner, String name, String desc) {
        return node instanceof MethodInsnNode call
            && call.owner.equals(owner) && call.name.equals(name) && call.desc.equals(desc);
    }

    /** Consume the unmodified native scalar and one argument, returning the same JVM type. */
    private static void insert(MethodNode method, AbstractInsnNode after, int local, String name, String descriptor) {
        var patch = new InsnList();
        patch.add(new VarInsnNode(Opcodes.ALOAD, local));
        patch.add(new MethodInsnNode(Opcodes.INVOKESTATIC, POLICY, name, descriptor, false));
        method.instructions.insert(after, patch);
        method.maxStack++;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
