package com.example.encroach.client;

import com.example.encroach.EncroachMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 내 탄 그림 폴더 (12/7 · 8차) — 게임 폴더 config/encroach/ammo_textures 에 넣은 그림을 잠식 탄 그림 대신 씀.
 * 잠식 모드 파일(jar)에는 다른 모드 그림을 넣지 않고, 플레이어 PC 의 폴더에서 그때그때 읽어 '항상 켜진 리소스 팩'으로 올림.
 * 어떤 그림을 어느 등급 · 구경에 쓸지 = 같은 폴더의 mapping.txt (없으면 기본값으로 만들어 둠, 한 줄에 '등급_구경 = 파일이름').
 * 폴더가 없거나 비어 있으면 아무것도 안 함 → 잠식이 그린 탄 그림 그대로.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID, value = Dist.CLIENT)
public final class AmmoTexturePack {
    private AmmoTexturePack() {}
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();

    static final Map<String, String> DEFAULT = new LinkedHashMap<>();
    static {
        String[][] m = {                                                                                     // 실제 탄 이름(12/7 · 10차)에 맞춘 짝
                {"crude_9mm", "9x19luger.png"}, {"normal_9mm", "9x19rip.png"}, {"fmj_9mm", "9x19pst.png"}, {"ap_9mm", "9x19ap.png"},
                {"crude_45acp", "45acp_rip.png"}, {"normal_45acp", "45acp_hs.png"}, {"fmj_45acp", "45acp_fmj.png"}, {"ap_45acp", "45acp_ap.png"},
                {"crude_556x45", "556x45hp.png"}, {"normal_556x45", "556x45m856.png"}, {"fmj_556x45", "556x45m855.png"}, {"ap_556x45", "556x45m995.png"},
                {"crude_762x39", "762x39sp.png"}, {"normal_762x39", "762x39hp.png"}, {"fmj_762x39", "762x39ps.png"}, {"ap_762x39", "762x39bp.png"},
                {"crude_308", "308un.png"}, {"normal_308", "308sp.png"}, {"fmj_308", "308m80.png"}, {"ap_308", "308m993.png"},
                {"crude_12g", "12g_db.png"}, {"normal_12g", "12g_flechette.png"}, {"fmj_12g", "12g_flechette.png"}, {"ap_12g", "12g_ap.png"},
                {"crude_545x39", "545x39t.png"}, {"normal_545x39", "545x39ps.png"}, {"fmj_545x39", "545x39pp.png"}, {"ap_545x39", "545x39bs.png"},
                {"crude_57x28", "57x28l191.png"}, {"normal_57x28", "57x28sb193.png"}, {"fmj_57x28", "57x28l191.png"}, {"ap_57x28", "57x28ss190.png"},
                {"crude_58x42", "58x42dbx95.png"}, {"normal_58x42", "58x42dbx95.png"}, {"fmj_58x42", "58x42dbp191.png"}, {"ap_58x42", "58x42dvc12.png"},
                {"crude_762x54", "762x54hp.png"}, {"normal_762x54", "762x54lps.png"}, {"fmj_762x54", "762x54fmj.png"}, {"ap_762x54", "762x54snb.png"},
                {"crude_338", "338ucw.png"}, {"normal_338", "338tacx.png"}, {"fmj_338", "338fmj.png"}, {"ap_338", "338ap.png"},
                {"ap_50bmg", "50bmg_api_t.png"}};
        for (String[] e : m) DEFAULT.put(e[0], e[1]);
    }

    @SubscribeEvent
    public static void packs(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.CLIENT_RESOURCES) return;
        try {
            Path cfg = FMLPaths.CONFIGDIR.get().resolve("encroach");
            Path src = cfg.resolve("ammo_textures");
            if (!Files.isDirectory(src)) return;
            Map<String, String> map = mapping(src);
            Path pack = cfg.resolve("ammo_texture_pack");
            Path out = pack.resolve("assets/encroach/textures/item/ammo");
            Path mdl = pack.resolve("assets/encroach/models/item/ammo");                                   // 12/7 · 11차: 기본 모델이 TaCZ 칸 그림 + 등급 표라, 내 그림은 모델까지 한 겹으로 덮어씀
            Files.createDirectories(out); Files.createDirectories(mdl);
            int n = 0;
            for (var en : map.entrySet()) {
                Path f = src.resolve(en.getValue()).normalize();
                Path dst = out.resolve(en.getKey() + ".png"), dm = mdl.resolve(en.getKey() + ".json");
                if (f.startsWith(src) && Files.isRegularFile(f)) {
                    Files.copy(f, dst, StandardCopyOption.REPLACE_EXISTING);
                    Files.writeString(dm, "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"encroach:item/ammo/" + en.getKey() + "\"}}", StandardCharsets.UTF_8);
                    n++;
                } else { Files.deleteIfExists(dst); Files.deleteIfExists(dm); }                               // 그림이 없으면 기본 그림
            }
            if (n == 0) return;
            Files.writeString(pack.resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":34,\"description\":\"Encroach ammo textures (config/encroach/ammo_textures)\"}}", StandardCharsets.UTF_8);
            var info = new PackLocationInfo("encroach_ammo_textures", Component.literal("잠식 탄 그림 (내 폴더)"), PackSource.BUILT_IN, Optional.empty());
            Pack p = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(pack), PackType.CLIENT_RESOURCES,
                    new PackSelectionConfig(true, Pack.Position.TOP, false));                                // 항상 켜짐
            if (p != null) { e.addRepositorySource(c -> c.accept(p)); LOG.info("[잠식] 내 탄 그림 {}장 사용 ({})", n, src); }
        } catch (Exception ex) {
            LOG.warn("[잠식] 내 탄 그림 폴더를 읽지 못함", ex);
        }
    }

    /** mapping.txt — 없으면 기본값으로 만들어 둠. '#' 줄은 설명 */
    static Map<String, String> mapping(Path src) throws java.io.IOException {
        Path mf = src.resolve("mapping.txt");
        if (!Files.exists(mf) || !Files.readString(mf, StandardCharsets.UTF_8).startsWith("# v2")) {           // v2 = 실제 탄 이름 짝 (예전 기본 파일은 새로 씀)
            StringBuilder b = new StringBuilder("# v2 잠식 탄 그림: 등급_구경 = 이 폴더의 그림 파일 이름 (32×32 권장) — 첫 줄 '# v2' 는 지우지 말 것\n# 등급: crude 조잡한 탄 · normal 일반탄 · fmj FMJ 탄 · ap 철갑탄\n");
            DEFAULT.forEach((k, v) -> b.append(k).append(" = ").append(v).append('\n'));
            Files.writeString(mf, b.toString(), StandardCharsets.UTF_8);
        }
        Map<String, String> m = new LinkedHashMap<>(DEFAULT);
        for (String line : Files.readAllLines(mf, StandardCharsets.UTF_8)) {
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#") || !t.contains("=")) continue;
            String k = t.substring(0, t.indexOf('=')).trim(), v = t.substring(t.indexOf('=') + 1).trim();
            if (DEFAULT.containsKey(k)) { if (v.isEmpty()) m.remove(k); else m.put(k, v); }
        }
        return m;
    }
}
