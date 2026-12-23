"""캐러밴 상인 대화 (12/10 · 77, 1단계) — 대화 갈래 · 대사(한 · 영)를 한 곳에서 정의 → data/encroach/caravan_dialogue/merchant.json + lang.
대사 인자: %1$s = 플레이어 이름 · %2$s = 상인 이름 · %3$s = 만난 횟수 · %4$s = 방향(동쪽 등).
줄: 문자열 = 그 대사 하나, 목록 = 그중 하나를 무작위로. 대답(choices): 플레이어가 하는 말 → next 노드 / action(shop · close · rob).
조건(if): hostile(평판 −60 이하 · 거래 거절 · 수배) · distrust(−30 이하) · trust(+30 이상) · ally(+60 이상) · first(처음 만남) · rain · fewvisits(3번 미만)
샷 힌트: A 상인(기본) · C 얼굴 가까이 · D 옆 · E 넓게(큰 순간). 2단계: 약탈 전투 · 3단계: 일거리 · 4단계: 숨은 이야기."""
import json, os
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "../.."))
OUT = os.path.join(ROOT, "src/main/resources/data/encroach/caravan_dialogue/merchant.json")
LANG = os.path.join(ROOT, "src/main/resources/assets/encroach/lang/")
KO, EN = {}, {}
def L(key, ko, en):
    k = "dlg.caravan." + key; KO[k] = ko; EN[k] = en; return k

# ---------------------------------------------------------------- 플레이어 대사 (대답)
C_SHOP = L("p.shop", "물건 좀 보자.", "Let me see what you've got.")
C_JOB = L("p.job", "혹시 내가 도울 일 있어?", "Anything I can help with?")
C_ROAD = L("p.road", "요즘 길은 어때?", "How are the roads lately?")
C_WHO = L("p.who", "넌 누구야?", "Who are you?")
C_ROB = L("p.rob", "가진 거 전부 내려놔.", "Put everything down. Now.")
C_BYE = L("p.bye", "몸조심해. 간다.", "Take care. I'm off.")
HUB = [{"text": C_SHOP, "next": "shop"}, {"text": C_JOB, "next": "jobs"}, {"text": C_ROAD, "next": "rumor"},
       {"text": C_WHO, "next": "who1", "if": "fewvisits"}, {"text": C_ROB, "next": "rob_confirm", "red": True}, {"text": C_BYE, "next": "bye"}]

N = {}
def node(id, lines, choices="hub", shot="A", action=None, close=False):
    N[id] = {"shot": shot, "lines": lines, "choices": choices, **({"action": action} if action else {}), **({"close": True} if close else {})}

# ---------------------------------------------------------------- 인사 (평판 · 만남 · 날씨에 따라)
node("greet_hostile", [L("greet.hostile", "꺼져. 호위 부르기 전에.", "Get lost. Before I call my guards.")],
     [{"text": L("p.hostile_leave", "…알았어, 간다.", "…Fine, I'm going."), "next": "bye_cold"}, {"text": C_ROB, "next": "rob_confirm", "red": True}])
node("greet_distrust", [[L("greet.distrust.1", "볼일만 보고 가. 표는 미리 꺼내 두고.", "Do your business and go. Tickets out first."),
                         L("greet.distrust.2", "…너구나. 손은 내가 보이는 데 둬.", "…You. Keep your hands where I can see them.")]],
     [{"text": L("p.shop_only", "물건만 보고 갈게.", "Just here to buy."), "next": "shop"}, {"text": C_ROB, "next": "rob_confirm", "red": True},
      {"text": L("p.leave", "…간다.", "…I'm leaving."), "next": "bye_cold"}])
node("greet_first", [L("greet.first.1", "처음 보는 얼굴이네. 총은 내려놓고 얘기하자고.", "Haven't seen you before. Lower the gun and let's talk."),
                     L("greet.first.2", "난 %2$s. 길 따라 장사하는 사람이야.", "Name's %2$s. I trade along the roads.")])
node("greet_ally", [[L("greet.ally.1", "%1$s! 살아 있었구나. 네 덕에 길이 좀 편해졌어.", "%1$s! You're alive. The roads got easier thanks to you."),
                     L("greet.ally.2", "왔구나, %1$s. 너한텐 제일 좋은 물건부터 꺼내 놨어.", "There you are, %1$s. I set the good stuff aside for you.")]])
node("greet_trust", [[L("greet.trust.1", "또 왔군, %1$s. 너라면 좋은 물건 먼저 보여 주지.", "Back again, %1$s. For you, the good stuff first."),
                      L("greet.trust.2", "%1$s, 마침 잘 왔어. 얘기할 사람이 필요했거든.", "%1$s, good timing. I needed someone to talk to.")]])
node("greet_rain", [L("greet.rain", "비 오는 날 장사는 공치는 날인데… 와 줬네, %1$s.", "Rainy days are dead days for trade… but you came, %1$s.")])
node("greet_again", [[L("greet.again.1", "또 왔군, %1$s. 오늘은 해독제가 좀 들어왔는데.", "Back again, %1$s. Got some antidotes in today."),
                      L("greet.again.2", "어, %1$s. %3$s번째 장이네. 단골이라 해야 하나.", "Oh, %1$s. That's market number %3$s. A regular now, huh."),
                      L("greet.again.3", "왔어? 길은 괜찮았고?", "You made it? Roads alright?")]])
ENTRY = [{"if": "hostile", "node": "greet_hostile"}, {"if": "distrust", "node": "greet_distrust"}, {"if": "first", "node": "greet_first"},
         {"if": "ally", "node": "greet_ally"}, {"if": "trust", "node": "greet_trust"}, {"if": "rain", "node": "greet_rain"}, {"node": "greet_again"}]

# ---------------------------------------------------------------- 상점 · 일거리(3단계 전) · 자기소개
node("shop", [[L("shop.1", "골라 봐. 값은 흥정 안 해.", "Take a look. Prices are fixed."),
               L("shop.2", "천천히 봐. 다 팔리면 끝이야.", "Take your time. When it's gone, it's gone.")]], [], action="shop", close=True)
node("jobs", [L("jobs.soon.1", "…있긴 한데, 아직 정리가 안 됐어.", "…There is, but I haven't sorted it out yet."),
              L("jobs.soon.2", "다음 장엔 맡길 일이 있을 거야. 그때 다시 물어봐.", "I'll have work for you next market. Ask me then.")],
     [{"text": L("p.ok", "알았어.", "Got it."), "next": "hub"}])
node("hub", [[L("hub.1", "또 볼일 있어?", "Anything else?"), L("hub.2", "그래서, 뭐가 필요해?", "So, what do you need?"),
              L("hub.3", "말해 봐.", "Go on.")]])
node("who1", [L("who.1", "그냥 장사꾼이야. 이 길 저 길 다니면서 필요한 걸 필요한 사람한테.", "Just a trader. Road to road, what people need, to who needs it.")],
     [{"text": L("p.pack", "그 배낭 무겁지 않아?", "Isn't that pack heavy?"), "next": "who2"}, {"text": L("p.i_see", "…그렇군.", "…I see."), "next": "hub"}], shot="C")
node("who2", [L("who.2", "무겁지. 그래도 이게 내 가게야.", "Heavy. But it's my shop."),
              L("who.3", "내려놓을 데가 없으면 메고 다니는 수밖에.", "No place to set it down, so I carry it.")], shot="D")

# ---------------------------------------------------------------- 소문 (무작위 하나)
RUMORS = [
    ("bridge", "북쪽 다리는 무너졌대. 돌아가려면 강 하류 쪽으로 가.", "The north bridge is down. Go round by the lower river."),
    ("scream", "요즘 밤에 비명 지르는 놈이 늘었어. 소리 나는 쪽으론 가지 마.", "More screamers at night lately. Don't walk toward the noise."),
    ("hospital", "도시 한가운데 병원엔 아직 약이 남아 있다더라. 대신 들어간 사람이 안 나왔대.", "They say the downtown hospital still has meds. Nobody who went in came out."),
    ("reservoir", "라디오에서 저수지 쪽 대피소 방송 들었어? …난 아직 못 믿겠어.", "Heard the reservoir shelter broadcast? …I still can't believe it."),
    ("next", "다음 장은 아마 %4$s 쪽일 거야. 길이 덜 막혔거든.", "Next market's probably to the %4$s. The roads are clearer."),
    ("guns", "총소리 내지 마. 무장한 놈들이 소리 듣고 몰려와. 감염체보다 그쪽이 더 귀찮아.", "Keep the shooting down. Armed crews follow the noise. Worse than the infected."),
    ("redmoon", "붉은 달 뜨는 밤엔 나도 장 안 열어. 그날은 아무 데도 가지 마.", "I don't open on red moon nights. Don't go anywhere then."),
    ("water", "정수기 하나 있으면 반은 산 거야. 물 때문에 죽는 사람이 제일 많아.", "A purifier's half of surviving. Water kills more people than anything."),
    ("ration", "배급소 사람들, 요즘 표 받는 게 깐깐해졌어. 위에서 뭐가 바뀌었나 봐.", "The ration posts got strict with tickets. Something changed up top."),
    ("mark", "이 화살표? …그건 나중에 얘기하자.", "This arrow? …Let's talk about that some other time."),
]
RUMOR_NODES = []
for k, ko, en in RUMORS:
    node("rumor_" + k, [L("rumor." + k, ko, en)],
         [{"text": L("p.more", "다른 소식은?", "Any other news?"), "next": "rumor"}, {"text": L("p.thanks", "알겠어, 고마워.", "Got it, thanks."), "next": "hub"}],
         shot="C" if k in ("reservoir", "mark") else "A")
    RUMOR_NODES.append("rumor_" + k)

# ---------------------------------------------------------------- 약탈 (1단계: 확인 → 호위와 전투 · 2단계에서 90초 · 성공 처리)
node("rob_confirm", [L("rob.confirm.1", "…농담이지? 뒤에 저 친구들 안 보여?", "…You're joking, right? See my friends back there?"),
                     L("rob.confirm.2", "지금 돌아서면 못 들은 걸로 할게.", "Walk away now and I never heard it.")],
     [{"text": L("p.rob_go", "농담 아니야. 수레 열어.", "Not joking. Open the cart."), "next": "rob_go", "red": True},
      {"text": L("p.rob_back", "…그래, 농담이었어.", "…Yeah. Just a joke."), "next": "rob_back"}], shot="E")
node("rob_go", [L("rob.go", "…후회할 거야. 쏴!", "…You'll regret this. Shoot!")], [], shot="E", action="rob", close=True)
node("rob_back", [L("rob.back", "재미없는 농담이네. 볼일 봤으면 가 봐.", "Not funny. If you're done, move along.")],
     [{"text": C_SHOP, "next": "shop"}, {"text": L("p.leave2", "간다.", "I'm going."), "next": "bye_cold"}], shot="D")

# ---------------------------------------------------------------- 작별 · 끊김
node("bye", [[L("bye.1", "살아남아. 손님이 줄면 나도 굶어.", "Stay alive. Fewer customers, and I starve too."),
              L("bye.2", "몸조심해. 다음 장에서 보자.", "Watch yourself. See you next market.")]], [], action="close", close=True)
node("bye_cold", [L("bye.cold", "…그래, 가.", "…Yeah. Go.")], [], action="close", close=True)
node("interrupt", [L("interrupt", "잠깐, 놈들이야!", "Wait—they're here!")], [], shot="E", action="close", close=True)

data = {"entry": ENTRY, "hub": HUB, "rumors": RUMOR_NODES, "nodes": N}
os.makedirs(os.path.dirname(OUT), exist_ok=True)
json.dump(data, open(OUT, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
# 평판 · 화면 글
for k, ko, en in (("rep.encroach.level.hostile", "적대", "Hostile"), ("rep.encroach.level.distrust", "불신", "Distrusted"),
                  ("rep.encroach.level.neutral", "중립", "Neutral"), ("rep.encroach.level.trust", "신뢰", "Trusted"), ("rep.encroach.level.ally", "동료", "Ally"),
                  ("rep.encroach.changed", "국가 세력 평판 %s → %s (%s)", "State reputation %s → %s (%s)"),
                  ("rep.encroach.next", " · %s까지 %s", " · %s in %s"),
                  ("rep.encroach.refuse", "평판이 너무 낮아 상인이 거래를 거절합니다.", "Your reputation is too low. The trader refuses."),
                  ("dlg.encroach.top", "평판 %s %s   ·   배급표 %s장", "Rep %s %s   ·   %s tickets"),
                  ("dlg.encroach.keys", "H 대화 기록  ·  ESC 끝내기", "H log  ·  ESC leave"),
                  ("dlg.encroach.skip", "Space ▶ 넘기기", "Space ▶ skip"), ("dlg.encroach.me", "나", "Me"),
                  ("dlg.encroach.log", "대화 기록", "Conversation log"),
                  *[("dlg.encroach.dir." + k, ko, en) for k, ko, en in (("north", "북", "north"), ("northeast", "북동", "northeast"), ("east", "동", "east"),
                    ("southeast", "남동", "southeast"), ("south", "남", "south"), ("southwest", "남서", "southwest"), ("west", "서", "west"), ("northwest", "북서", "northwest"))]):
    KO[k] = ko; EN[k] = en
for fn, d in (("ko_kr.json", KO), ("en_us.json", EN)):
    p = LANG + fn; j = json.load(open(p, encoding="utf-8")); j.update(d)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("nodes", len(N), "lines", len(KO))
