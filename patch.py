p = 'src/main/java/com/cubedrip/client/render/CosmeticModels.java'
s = open(p, encoding='utf-8').read()
decl = '    private static final Map<String, VoxelModel[]> CLOTHES = new HashMap<>();\n'
assert decl in s
s = s.replace(decl, '', 1)
anchor = '    private static final Map<String, VoxelModel> MODELS = new HashMap<>();\n'
assert anchor in s
s = s.replace(anchor, anchor + decl, 1)
open(p, 'w', encoding='utf-8').write(s)
print('CLOTHES sorrend javitva')
