"""15차 오브젝트 (요구 #146): 물건이 올려져 있지 않은 빈 편의점 카운터 — 카운터(specs7)와 같은 몸통·라임색 상판, 위는 비움."""
from specs7 import COUNTER
PLAIN_COUNTER = COUNTER[:2]                                                 # 흰 서랍 몸통 + 라임 상판 (계산 바구니·흰 받침 없음)
ALL15 = [
    ("store_counter_plain", PLAIN_COUNTER, (1, 1, 1), "", "편의점 카운터 (빈 상판)", "Store Counter (Clear Top)", "facility"),
]
