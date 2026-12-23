package com.example.encroach.compat;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 잠식 탄 팩을 ZeroContact 탄 팩 폴더(config/zerocontact/packs/encroach_ammo)로 풂 (12/7 · 3차).
 * 모드 생성자에서 부름 → ZeroContact 는 아이템 등록(RegisterEvent) 때 팩을 읽으므로 같은 실행에서 바로 반영됨.
 * 조잡한 탄 · FMJ 탄 · AP 탄이 ZeroContact 탄이 되어 Alt 탄 고르기 창 · 방탄복 관통 등급과 그대로 맞물림.
 */
public final class ZcAmmoPack {
    private ZcAmmoPack() {}
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public static void extract() {
        try (InputStream idx = ZcAmmoPack.class.getResourceAsStream("/zc_pack/index.txt")) {
            if (idx == null) { LOG.warn("[잠식] zc_pack/index.txt 없음"); return; }
            Path root = FMLPaths.GAMEDIR.get().resolve("config/zerocontact/packs");
            int n = 0;
            for (String line : new String(idx.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                String rel = line.trim();
                if (rel.isEmpty() || rel.contains("..")) continue;
                try (InputStream in = ZcAmmoPack.class.getResourceAsStream("/zc_pack/" + rel)) {
                    if (in == null) continue;
                    Path out = root.resolve(rel).normalize();
                    if (!out.startsWith(root)) continue;
                    Files.createDirectories(out.getParent());
                    Files.copy(in, out, StandardCopyOption.REPLACE_EXISTING);
                    n++;
                }
            }
            LOG.info("[잠식] ZeroContact 탄 팩 {}개 파일 → {}", n, root.resolve("encroach_ammo"));
        } catch (Exception e) {
            LOG.error("[잠식] ZeroContact 탄 팩 풀기 실패", e);
        }
    }
}
