# 캐러밴 상인 음성 대본 (ElevenLabs 보이스 디자인 테스트용) — lang 에서 뽑고, 이름 · 숫자가 들어가는 줄은 '음성용' 문장으로 바꿈
import json
ko=json.load(open("src/main/resources/assets/encroach/lang/ko_kr.json",encoding="utf-8"))
d=json.load(open("src/main/resources/data/encroach/caravan_dialogue/merchant.json",encoding="utf-8"))
# 이름 · 숫자 · 방향이 바뀌는 줄 → 녹음은 이 문장으로 (자막은 그대로 이름이 나옴)
VOICE={
 "dlg.caravan.greet.first.2":"난 이 길 따라 장사하는 사람이야.",
 "dlg.caravan.greet.ally.1":"살아 있었구나! 네 덕에 길이 좀 편해졌어.",
 "dlg.caravan.greet.ally.2":"왔구나. 너한텐 제일 좋은 물건부터 꺼내 놨어.",
 "dlg.caravan.greet.trust.1":"또 왔군. 너라면 좋은 물건 먼저 보여 주지.",
 "dlg.caravan.greet.trust.2":"마침 잘 왔어. 얘기할 사람이 필요했거든.",
 "dlg.caravan.greet.rain":"비 오는 날 장사는 공치는 날인데… 와 줬네.",
 "dlg.caravan.greet.again.1":"또 왔군. 오늘은 해독제가 좀 들어왔는데.",
 "dlg.caravan.greet.again.2":"어, 또 왔네. 이쯤 되면 단골이라 해야 하나.",
 "dlg.caravan.rumor.next":"다음 장은 아마 길이 덜 막힌 쪽일 거야. 라디오 잘 들어 둬.",
 "caravan.encroach.line.help":"덕분에 살았어. 이번 장은 좀 깎아 주지.",
}
# 연기 지시 (붙여넣지 말고 참고만)
ACT={
 "greet.hostile":"낮고 차갑게, 위협","greet.distrust":"경계, 무뚝뚝","greet.first":"반쯤 경계, 능청","greet.ally":"반가움, 웃음기",
 "greet.trust":"편하게, 친근","greet.rain":"한숨 섞어 투덜, 끝은 반갑게","greet.again":"가볍게","shop":"장사꾼 말투, 여유",
 "jobs":"머뭇거리다 담담하게","hub":"짧게, 재촉 없이","who":"담담, 약간 쓸쓸","rumor":"목소리 낮춰 귀띔하듯",
 "rob.confirm":"당황 → 바로 굳은 목소리","rob.go":"이를 악물고, 마지막 '쏴!'는 크게 외침","rob.back":"안도 섞인 냉소",
 "bye":"따뜻하게","bye.cold":"짧고 차갑게","interrupt":"다급하게 외침",
 "line.greet":"외치듯 호객","line.thanks":"만족","line.poor":"딱 잘라","line.closing":"크게 외침, 호객",
 "line.threat":"화남, 크게","line.bye":"따뜻하게","line.refuse":"냉랭","line.warn":"낮게 경고",
 "line.help":"숨 고르며 고마움","line.armed_thanks":"전투 직후, 거친 숨 + 고마움",
}
# 12/12: ElevenLabs 오디오 태그 — 영어로, 말 '앞'에 (태그는 뒤따르는 말에만 걸림. 뒤에 붙인 한국어 태그는 못 읽음)
TAG={
 "greet.hostile":"low, cold, threatening","greet.distrust":"wary, curt","greet.first":"half-wary, sly","greet.ally":"glad, warm, smiling",
 "greet.trust":"relaxed, friendly","greet.again":"casual, light","shop":"easygoing trader","jobs":"hesitant, then matter-of-fact",
 "hub":"short, unhurried","who":"calm, a little lonely","rumor":"lowered voice, confidential",
 "rob.confirm":"cold, firm","rob.back":"relieved, dry sneer","bye":"warmly","bye.cold":"short, cold","interrupt":"urgent, shouting",
 "line.greet":"calling out to passersby","line.thanks":"satisfied","line.poor":"flatly, curt","line.closing":"shouting, calling out",
 "line.threat":"angry, loud","line.bye":"warmly","line.refuse":"icy","line.warn":"low warning",
 "line.help":"catching breath, grateful","line.armed_thanks":"out of breath, rough, grateful",
}
# 한 줄 안에서 말투가 바뀌는 줄: (앞 태그, 나누는 곳, 뒤 태그)
SPLIT={
 "dlg.caravan.greet.rain":("grumbling, sighs","… ","warmly"),
 "dlg.caravan.rob.confirm.1":("startled","? ","suddenly cold"),
 "dlg.caravan.rob.go":("through gritted teeth",". ","shouting"),
}
def best(D,k):
    b=""
    for a in D:
        if a in k and len(a)>len(b): b=a
    return D.get(b,"")
def tagged(k,txt):
    if k in SPLIT:
        t1,sep,t2=SPLIT[k]; a,b=txt.split(sep,1)
        return f"[{t1}] {a}{sep.rstrip()} [{t2}] {b}"
    t=best(TAG,k)
    return f"[{t}] {txt}" if t else txt
def act(k):
    best=""
    for a,v in ACT.items():
        if a in k and len(a)>len(best): best=a
    return ACT.get(best,"")
rows=[]; seen=set()
def add(sec,k):
    if k in seen: return
    seen.add(k); fid="caravan_"+k.replace("dlg.caravan.","").replace("caravan.encroach.line.","bark.").replace(".","_")
    txt=VOICE.get(k,ko[k]); rows.append((sec,fid,tagged(k,txt),act(k),k in VOICE,ko[k]))
SEC=[("인사","greet_"),("거래 · 일거리","shop jobs hub".split()),("상인 이야기","who"),("소문","rumor_"),("약탈","rob_"),("작별 · 끊김","bye interrupt".split())]
for id,n in d["nodes"].items():
    sec=next(s for s,p in SEC if (id.startswith(p) if isinstance(p,str) else any(id.startswith(x) for x in p)))
    for l in n["lines"]:
        for k in (l if isinstance(l,list) else [l]): add(sec,k)
for k in ["greet","thanks","poor","closing","threat","warn","refuse","help","armed_thanks"]: add("장터 외침 (대화창 밖)", "caravan.encroach.line."+k)
out=[]
P=out.append
P("잠식 — 캐러밴 상인 음성 대본 (ElevenLabs 보이스 디자인 테스트용)")
P("="*60)
P("")
P("[1] 보이스 디자인에 넣을 '목소리 설명' — v3 (12/11: 발음 · 억양 안정)")
P("")
P("※ v2 에서 억양이 과하고 AI 같았던 부분 → '서울 표준어 원어민 · 또박또박 · 억양 폭 작게 · 연극적이지 않게'를 명시")
P("※ 설정: Guidance scale 28~33% / 대사 만들 때 모델 Eleven v4 · 언어 한국어 · Stability 55~60% · Similarity 60~65% · 오디오 효과 끔")
P("")
P("■ A안 — 기본 (추천 · v5: 마디마다 힘 있게)")
P("An ordinary native Korean man in his early 40s from Seoul, speaking natural standard Seoul Korean with clear, precise pronunciation. Medium pitch, not deep, with a clean, open, non-nasal tone and natural chest resonance; plain and unpretentious, not trying to sound cool. Firm, confident and energetic delivery with good projection; every phrase is spoken with clear intent and natural stress on key words, alert and engaged, never sleepy or mumbling. Moderate pitch range, sentence endings fall firmly and never rise or sing. Conversational, like a real street trader talking face to face, not acting, narrating or announcing. Studio-quality recording, close-mic, noise-free, artifact-free.")
P("(평범한 40대 초반 서울 출신 한국 남성, 서울 표준어 · 또렷한 발음, 중간 음높이 · 콧소리 없음 · 꾸밈없음 / 단단하고 자신감 있게 힘 있는 발성, 마디마다 분명한 의도와 핵심 단어에 자연스러운 강세, 깨어 있고 졸리거나 웅얼거리지 않음, 억양 폭 중간, 말끝은 단호하게 내림 / 실제 노점 상인이 마주 보고 말하듯 / 스튜디오 음질)")
P("")
P("■ B안 — 더 낮고 무뚝뚝한")
P("A native Korean man in his early 50s, speaking standard Seoul Korean with crisp, careful articulation. Deep, calm, mature voice with minimal pitch variation and a flat, matter-of-fact delivery; short sentences, falling endings, no exaggerated emotion. Sounds like a real, tired but steady trader, not a voice actor. Perfect audio quality, close-mic, noise-free.")
P("(50대 초반, 서울 표준어 · 또박또박, 깊고 차분, 음높이 변화 최소, 사무적이고 평탄한 말투, 말끝 내림, 과장 없음, 성우 같지 않게 / 완벽한 음질)")
P("")
P("※ 쓰지 말 말: raspy · gravelly · gritty · smoke · dust · wasteland · post-apocalyptic · dramatic · expressive · theatrical · deep · low · husky · authoritative · narrator (억양이 과해지거나 무게 잡는 톤 · 잡음이 섞이기 쉬움)")
P("※ 방독면 낀 먹먹한 소리는 파일을 받은 뒤 제가 효과로 입혀 드릴게요")
P("")
P("[2] '미리 듣기 문장' (Text to preview — 100자 이상 필요, 아래를 그대로 붙여넣기)")
P("")
P("처음 보는 얼굴이네. 총은 내려놓고 얘기하자고. 난 이 길 따라 장사하는 사람이야. 골라 봐, 값은 흥정 안 해. 요즘 밤에 비명 지르는 놈이 늘었어. 소리 나는 쪽으론 가지 마. …농담이지? 뒤에 저 친구들 안 보여? 살아남아. 손님이 줄면 나도 굶어.")
P("")
P("→ 후보 3개를 들어 보고 마음에 드는 걸 저장한 뒤, 아래 대사를 한 줄씩 생성해 파일로 받으면 돼요.")
P("→ 받은 파일 이름은 각 줄 앞의 파일 이름으로 바꿔 주시면 제가 그대로 모드에 연결해요 (mp3 · wav 둘 다 괜찮아요).")
P("")
out[:]=[l.replace("(","[").replace(")","]") for l in out]   # 12/11: 괄호 ( ) → [ ] (사용자 요청) — 대사 목록 앞부분만
P("[3] 대사 목록 — 따옴표 안을 [태그] 까지 통째로 붙여넣기")
P("※ 12/12: 태그는 영어로 문장 '앞'에 둠 — ElevenLabs 는 태그 뒤에 오는 말에만 말투를 입히고, 영어 태그를 가장 잘 알아들음")
P("※ 태그가 잘 안 먹으면 Stability 를 40~50% 로 조금 내려 보기 (높으면 태그를 무시하고 평탄하게 읽음)")
P("※ '연기 참고' 줄은 한국어 설명이라 붙여넣지 않음")
cur=None; n=0
for sec,fid,txt,a,v,orig in rows:
    if sec!=cur: P(""); P(f"■ {sec}"); cur=sec
    n+=1
    P(f"{n:2d}. {fid}")
    P(f"    \"{txt}\"")
    if a: P(f"    연기 참고: {a}")
    if v: P(f"    ※ 화면 자막: {orig.replace('%1$s','[플레이어 이름]').replace('%2$s','[상인 이름]').replace('%3$s','[N]').replace('%4$s','[방향]').replace('%s%%','[N]%')}  → 이름 · 숫자는 자막에만 나오고 목소리는 위 문장으로")
P("")
P(f"총 {n}줄 (장터 작별 외침은 38번 파일을 같이 씀)")
P("")
P("[4] 테스트 팁")
P("- 처음엔 1(위협) · 7(반가움) · 25(귀띔) · 36(외침) · 41(다급) · 45(호객)번처럼 감정이 다른 줄 몇 개만 만들어 목소리가 한국어로 자연스러운지 먼저 확인")
P("- 같은 문장도 생성할 때마다 조금씩 달라요. 마음에 들 때까지 다시 생성")
P("- 무료 플랜 파일은 비상업 · 출처 표기 조건이 있어요. 모드를 배포할 거면 최종본은 유료 플랜에서 받기")
open("tools/caravan/voice/캐러밴_상인_음성대본.txt","w",encoding="utf-8-sig").write("\r\n".join(out))
print(n)
