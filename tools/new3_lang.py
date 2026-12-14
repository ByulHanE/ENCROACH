"""신규 3종(로펜 · 알프 · 반려견) 언어 — python3 tools/new3_lang.py"""
import json, collections
R = "/home/claude/encroach/src/main/resources/assets/encroach/lang"
KO = {
 "entity.encroach.ropen": "로펜", "entity.encroach.ropen_spore": "로펜 포자 덩어리", "entity.encroach.alp_mite": "알프", "entity.encroach.companion_dog": "반려견",
 "item.encroach.ropen_spawn_egg": "로펜 생성 알", "item.encroach.alp_mite_spawn_egg": "알프 생성 알", "item.encroach.companion_dog_spawn_egg": "반려견 생성 알",
 "item.encroach.ropen_spore_sac": "로펜 포자낭", "item.encroach.tweezers": "핀셋", "item.encroach.tweezers.desc": "남의 목덜미에 붙은 알프를 떼는 시간 절반 · 발악 절반 (웅크리고 우클릭을 누르고 있기)",
 "item.encroach.alp_carcass": "알프 사체", "item.encroach.dog_food": "수제 개 사료", "item.encroach.dog_food.desc": "개에게 먹이거나 반려 그릇에 담기 · 사람이 먹으면 개밥 체기",
 "item.encroach.kibble_bag": "건사료 봉지", "item.encroach.kibble_bag.desc": "반려 그릇에 우클릭 · %s회분 남음", "block.encroach.pet_bowl": "반려 그릇",
 "effect.encroach.alp_ride": "알프 기생", "effect.encroach.alp_trace": "알프의 흔적", "effect.encroach.kibble_gut": "개밥 체기",
 "message.encroach.alp.latched": "무언가 목덜미를 파고든다…", "message.encroach.alp.self": "목덜미에 손이 닿지 않는다 — 다른 사람이 떼어 줘야 한다",
 "message.encroach.alp.removing": "%s 이(가) 목덜미의 알프를 떼는 중 — 움직이지 마세요", "message.encroach.alp.jumped": "알프가 손으로 옮겨 붙었다!",
 "message.encroach.alp.removed": "알프를 떼어 냈다", "message.encroach.alp.removed_self": "목덜미의 알프가 떨어져 나갔다", "hud.encroach.alp.removing": "알프 떼는 중",
 "message.encroach.dog.tamed": "개가 꼬리를 흔든다 — 이제 당신을 따른다",
 "message.encroach.dog.cmd.0": "따라와", "message.encroach.dog.cmd.1": "앉아", "message.encroach.dog.cmd.2": "엎드려", "message.encroach.dog.cmd.3": "여기 지켜 (반경 안에서만)", "message.encroach.dog.cmd.4": "자유롭게",
 "message.encroach.pet_bowl": "반려 그릇 — 사료 %s/4 · 물 %s/4",
 "subtitles.encroach.dog.bark": "개가 짖음", "subtitles.encroach.dog.growl": "개가 으르렁거림", "subtitles.encroach.dog.whine": "개가 낑낑거림",
 "subtitles.encroach.dog.pant": "개가 헥헥거림", "subtitles.encroach.dog.hurt": "개가 깨갱거림", "subtitles.encroach.dog.death": "개가 죽음",
}
EN = {
 "entity.encroach.ropen": "Ropen", "entity.encroach.ropen_spore": "Ropen Spore Clump", "entity.encroach.alp_mite": "Alp", "entity.encroach.companion_dog": "Companion Dog",
 "item.encroach.ropen_spawn_egg": "Ropen Spawn Egg", "item.encroach.alp_mite_spawn_egg": "Alp Spawn Egg", "item.encroach.companion_dog_spawn_egg": "Companion Dog Spawn Egg",
 "item.encroach.ropen_spore_sac": "Ropen Spore Sac", "item.encroach.tweezers": "Tweezers", "item.encroach.tweezers.desc": "Half the time to pull an Alp off someone else's neck, half the struggling (sneak + hold right-click)",
 "item.encroach.alp_carcass": "Alp Carcass", "item.encroach.dog_food": "Homemade Dog Food", "item.encroach.dog_food.desc": "Feed a dog or fill a pet bowl · people who eat it get Kibble Gut",
 "item.encroach.kibble_bag": "Kibble Bag", "item.encroach.kibble_bag.desc": "Right-click a pet bowl · %s servings left", "block.encroach.pet_bowl": "Pet Bowl",
 "effect.encroach.alp_ride": "Alp Ride", "effect.encroach.alp_trace": "Alp Trace", "effect.encroach.kibble_gut": "Kibble Gut",
 "message.encroach.alp.latched": "Something burrows into the back of your neck…", "message.encroach.alp.self": "You can't reach the back of your neck — someone else has to pull it off",
 "message.encroach.alp.removing": "%s is pulling the Alp off your neck — hold still", "message.encroach.alp.jumped": "The Alp jumped onto your hand!",
 "message.encroach.alp.removed": "Alp removed", "message.encroach.alp.removed_self": "The Alp came off your neck", "hud.encroach.alp.removing": "Removing Alp",
 "message.encroach.dog.tamed": "The dog wags its tail — it follows you now",
 "message.encroach.dog.cmd.0": "Follow", "message.encroach.dog.cmd.1": "Sit", "message.encroach.dog.cmd.2": "Lie down", "message.encroach.dog.cmd.3": "Guard here (stays in range)", "message.encroach.dog.cmd.4": "Free",
 "message.encroach.pet_bowl": "Pet bowl — food %s/4 · water %s/4",
 "subtitles.encroach.dog.bark": "Dog barks", "subtitles.encroach.dog.growl": "Dog growls", "subtitles.encroach.dog.whine": "Dog whines",
 "subtitles.encroach.dog.pant": "Dog pants", "subtitles.encroach.dog.hurt": "Dog yelps", "subtitles.encroach.dog.death": "Dog dies",
}
for f, d in (("ko_kr.json", KO), ("en_us.json", EN)):
    p = f"{R}/{f}"; j = json.load(open(p, encoding="utf-8"), object_pairs_hook=collections.OrderedDict); j.update(d)
    json.dump(j, open(p, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
print("ok", len(KO))
