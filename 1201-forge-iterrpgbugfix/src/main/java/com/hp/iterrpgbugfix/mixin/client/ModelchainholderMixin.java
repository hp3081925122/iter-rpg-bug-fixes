package com.hp.iterrpgbugfix.mixin.client;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.client.model.geom.ModelPart;
import net.thirdlife.iterrpg.client.model.Modelchainholder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 MODEL-01：修正 Modelchainholder 构造器从根部件错查 segment1/2/3 的路径，改为从 chain 子节点获取以防 NoSuchElementException。
 */
@Mixin(Modelchainholder.class)
public abstract class ModelchainholderMixin {

    @Redirect(
            method = "<init>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/geom/ModelPart;getChild(Ljava/lang/String;)Lnet/minecraft/client/model/geom/ModelPart;"))
    private ModelPart iterBugFix$resolveChainSegmentChild(ModelPart root, String childName) {
        if (IterBugFixConfig.isClientRenderOptimizationEnabled()
                && ("segment1".equals(childName) || "segment2".equals(childName) || "segment3".equals(childName))
                && !root.hasChild(childName)
                && root.hasChild("chain")) {
            return root.getChild("chain").getChild(childName);
        }
        return root.getChild(childName);
    }
}
