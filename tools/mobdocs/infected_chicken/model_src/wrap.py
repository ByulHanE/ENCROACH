import re, sys
s=open('/tmp/chick/cock/moj_model.java').read()
m=re.search(r'return LayerDefinition.create\(modelData, (\d+), (\d+)\);', s); TW,TH=m.groups()
a=s.index('    public static LayerDefinition createBodyLayer() {'); b=m.start()
layer=s[a:b]+'        return LayerDefinition.create(modelData, %s, %s);\n    }\n'%(TW,TH)
names=re.findall(r'(\w+)Data = (\w+)\.addOrReplaceChild\("(\w+)"', layer)
var2name={var:name for var,par,name in names}
fields='\n'.join('\tprivate final ModelPart %s;'%n for _,_,n in names)
inits=['\t\tthis.%s = %s.getChild("%s");'%(name,'root' if par=='r' else 'this.'+var2name[par[:-4]],name) for var,par,name in names]
layer=layer.replace('    ','\t')
extra=open('/tmp/chick/anim_part.java').read() if len(sys.argv)>1 else '''\t@Override
\tpublic void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
\t\tthis.root().getAllParts().forEach(ModelPart::resetPose);
\t}
'''
iface=open('/tmp/chick/anim_iface.java').read() if len(sys.argv)>1 else ''
gen='<T extends Entity & InfectedChickenModel.Animated>' if len(sys.argv)>1 else '<T extends Entity>'
imp='import net.minecraft.world.entity.AnimationState;\nimport com.encroach.client.animation.InfectedChickenAnimations;\n' if len(sys.argv)>1 else ''
java='''package com.encroach.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
'''+imp+'''
/**
 * 코카트리스(infected_chicken) — 초기 감염 닭 디자인(11월 22일, tools/inf_chicken.py)을 바탕으로 만든 모델.
 * 바닐라 닭 몸 · 비틀려 꺾인 목에 매달린 머리 · 뼈 날개 + 배 주머니(감염 알 3) · 꼬리 촉수 · 찢긴 볏 · 부리 안 이빨 · 발목이 뒤로 꺾인 다리.
 * 텍스처: textures/infected_chicken.png ('''+TW+'''x'''+TH+'''), 발광: textures/infected_chicken_eyes.png (오른쪽 눈만).
 * 원본 데이터: model_src/cockatrice.py (inflib) — 고칠 때는 원본을 고쳐 다시 만들 것. modid · 패키지는 실제 모드에 맞게 바꿀 것.
 */
public class InfectedChickenModel'''+gen+''' extends HierarchicalModel<T> {
'''+iface+'''\tpublic static final ModelLayerLocation LAYER_LOCATION =
\t\t\tnew ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("encroach", "infected_chicken"), "main");
\tprivate final ModelPart root;
'''+fields+'''

\tpublic InfectedChickenModel(ModelPart root) {
\t\tthis.root = root;
'''+'\n'.join(inits)+'''
\t}

'''+layer+'''
\t@Override
\tpublic ModelPart root() {
\t\treturn this.root;
\t}

'''+extra+'''}
'''
open('/tmp/chick/cock/InfectedChickenModel.java','w').write(java)
print(len(names),'bones')
