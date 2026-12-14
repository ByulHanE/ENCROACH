"""업데이트 내역(tools/deliver/history.txt) 맨 위 '## 버전 0.067 업데이트' 에서 버전을 꺼냄."""
import re
for line in open('tools/deliver/history.txt', encoding='utf-8'):
    m = re.match(r'##\s*버전\s+([0-9]+\.[0-9]+)', line)
    if m:
        print(m.group(1)); break
else:
    raise SystemExit('history.txt 에서 버전을 찾지 못함')
