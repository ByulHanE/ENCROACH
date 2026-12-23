package com.example.encroach.client.renderer;

import com.encroach.tacgear.client.mob.BdPiece;

import java.util.Set;

/**
 * 블랙 디비전 엔티티(웨지 · 경호원)가 구현: 지금 그릴 TacGear 장비.
 * <ul>
 *   <li>살아 있을 때 — 웨지: {@code EnumSet.allOf(BdPiece.class)} · 경호원: {@code EnumSet.complementOf(EnumSet.of(BdPiece.JACKET))}</li>
 *   <li>시체(파밍 뒤) — 가져간 칸(BdLoot: 0 헬멧 · 1 마스크 · 2 캐리어)은 빼고 그림. 벨트 · 권총집 · 점퍼는 가져갈 수 없으므로 남김.</li>
 * </ul>
 * 헬멧이나 방독면이 들어 있으면 렌더러가 웨지 얼굴 큐브(face_detail)를 숨김(방식 A).
 */
public interface BdGearWearer {
    Set<BdPiece> bdPieces();
}
