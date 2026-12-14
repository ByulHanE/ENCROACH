"""캐러밴 장터 글 (12/10 · 76) → lang ko/en. 대사는 「잠식 떠돌이 상인 기획서」 성격과 대사 표. 실제 기관 · 상표 없음."""
import json, os
P = os.path.join(os.path.dirname(__file__), "../../src/main/resources/assets/encroach/lang/")
KO = {
 "block.encroach.caravan_cart": "캐러밴 짐수레", "block.encroach.caravan_awning": "캐러밴 골함석 차양", "block.encroach.caravan_display_crate": "캐러밴 진열대",
 "block.encroach.caravan_lantern_pole": "캐러밴 깡통 작업등", "block.encroach.caravan_campfire": "캐러밴 드럼통 불", "block.encroach.caravan_banner": "캐러밴 경보 간판",
 "container.encroach.caravan_cart": "캐러밴 짐수레 (남은 재고)",
 "trader.encroach.title.2": "캐러밴 상인 %s", "trader.encroach.shop.2": "▣ 캐러밴 장터",
 "caravan.encroach.line.greet": "어서 와. 총은 내려놓고 얘기하자고.",
 "caravan.encroach.line.thanks": "좋은 물건 골랐어. 다음 장에서도 보자고.",
 "caravan.encroach.line.poor": "표가 모자라는데. 외상은 안 해.",
 "caravan.encroach.line.closing": "슬슬 짐 싼다! 살 거면 지금이야.",
 "caravan.encroach.line.threat": "이봐, 손대면 거래는 끝이야!",
 "caravan.encroach.line.bye": "살아남아. 손님이 줄면 나도 굶어.",
 "caravan.encroach.line.refuse": "너하곤 장사 안 해. 저번 일 잊었어?",
 "caravan.encroach.line.warn": "거기 손대지 마. 한 번은 봐준다.",
 "caravan.encroach.line.help": "덕분에 살았어. 이번 장은 %s%% 깎아 주지.",
 "caravan.encroach.line.armed_thanks": "놈들을 쫓아냈군. 이건 공짜야, 받아.",
 "message.encroach.caravan.broadcast": "캐러밴 장터 소식: X %s · Z %s 근처에 %s분 뒤 장이 섭니다. %s분 동안만 열립니다. 배급표를 챙기세요.",
 "message.encroach.caravan.open": "캐러밴 장터가 열렸습니다 — X %s · Z %s. 약 %s분 뒤 철수합니다.",
 "message.encroach.caravan.closing": "캐러밴 장터 마감 1분 전입니다 — X %s · Z %s.",
 "message.encroach.caravan.closed": "캐러밴이 짐을 싸고 떠났습니다. 다음 장을 기다리세요.",
 "message.encroach.caravan.aborted": "캐러밴 장터에 소란이 일어 장이 일찍 끝났습니다.",
 "message.encroach.caravan.armed": "경고: 무장 세력이 캐러밴 장터 쪽으로 움직입니다 — X %s · Z %s.",
 "message.encroach.caravan.dead": "캐러밴 상인과 연락이 끊겼습니다 — X %s · Z %s. 짐수레만 남았다는 소식입니다.",
 "message.encroach.caravan.look": "상인의 물건입니다. 상인에게 말을 거세요.",
}
EN = {
 "block.encroach.caravan_cart": "Caravan Cart", "block.encroach.caravan_awning": "Caravan Tin Awning", "block.encroach.caravan_display_crate": "Caravan Display Crate",
 "block.encroach.caravan_lantern_pole": "Caravan Can Lantern", "block.encroach.caravan_campfire": "Caravan Drum Fire", "block.encroach.caravan_banner": "Caravan Alarm Sign",
 "container.encroach.caravan_cart": "Caravan Cart (leftover stock)",
 "trader.encroach.title.2": "Caravan Trader %s", "trader.encroach.shop.2": "▣ Caravan Market",
 "caravan.encroach.line.greet": "Welcome. Put the gun down and let's talk.",
 "caravan.encroach.line.thanks": "Good pick. See you at the next market.",
 "caravan.encroach.line.poor": "You're short on tickets. No credit.",
 "caravan.encroach.line.closing": "Packing up soon! Buy now or never.",
 "caravan.encroach.line.threat": "Hey, touch me and the deal's off!",
 "caravan.encroach.line.bye": "Stay alive. Fewer customers, and I starve too.",
 "caravan.encroach.line.refuse": "I don't trade with you. Forgot what you did?",
 "caravan.encroach.line.warn": "Hands off that. I'll let it slide once.",
 "caravan.encroach.line.help": "You saved my hide. %s%% off for you this market.",
 "caravan.encroach.line.armed_thanks": "You drove them off. This one's free, take it.",
 "message.encroach.caravan.broadcast": "Caravan news: a market opens near X %s · Z %s in %s min. Open for %s min only. Bring your ration tickets.",
 "message.encroach.caravan.open": "The caravan market is open — X %s · Z %s. Packing up in about %s min.",
 "message.encroach.caravan.closing": "One minute until the caravan market closes — X %s · Z %s.",
 "message.encroach.caravan.closed": "The caravan packed up and moved on. Wait for the next market.",
 "message.encroach.caravan.aborted": "Trouble broke out at the caravan market. It closed early.",
 "message.encroach.caravan.armed": "Warning: an armed group is moving toward the caravan market — X %s · Z %s.",
 "message.encroach.caravan.dead": "We lost contact with the caravan trader — X %s · Z %s. Word is only the cart is left.",
 "message.encroach.caravan.look": "These are the trader's goods. Talk to the trader.",
}
for fn, d in (("ko_kr.json", KO), ("en_us.json", EN)):
    p = P + fn; j = json.load(open(p, encoding="utf-8")); j.update(d)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("lang", len(KO), len(EN))
